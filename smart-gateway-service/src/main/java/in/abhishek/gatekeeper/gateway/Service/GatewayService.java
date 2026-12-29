package in.abhishek.gatekeeper.gateway.Service;

import in.abhishek.gatekeeper.gateway.dto.requestDTO.IdempotencyRecord;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.GatewayErrorResponse;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.GatewayRoute;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.HeaderRule;
import in.abhishek.gatekeeper.gateway.event.AnalyticsEventMessage;
import in.abhishek.gatekeeper.gateway.event.AnalyticsEventProducer;
import in.abhishek.gatekeeper.gateway.model.CompiledRoute;
import in.abhishek.gatekeeper.gateway.model.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Path;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class GatewayService {

    private final RouteRegistry routeRegistry;
    private final ObjectMapper objectMapper;
    private final RateLimitService rateLimitService;
    private final IdempotencyService idempotencyService;
    private final RestClient restClient;
    private final AnalyticsEventProducer analyticsEventProducer;

    public GatewayService(RouteRegistry routeRegistry,ObjectMapper objectMapper, RateLimitService rateLimitService,
                          IdempotencyService idempotencyService, RestClient.Builder restClientBuilder,
                          AnalyticsEventProducer analyticsEventProducer){
        this.routeRegistry = routeRegistry;
        this.objectMapper = objectMapper;
        this.rateLimitService = rateLimitService;
        this.idempotencyService = idempotencyService;
        this.restClient = restClientBuilder.build();
        this.analyticsEventProducer = analyticsEventProducer;
    }

    public ResponseEntity<byte[]> handle(HttpServletRequest request) throws IOException {
        long startedAt = System.nanoTime();

        String outcome = "TARGET_ERROR";
        int statusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
        boolean rateLimited = false;
        HttpHeaders policyHeaders = new HttpHeaders();

        String correlationId = correlationId(request);

        Optional<CompiledRoute> matchesRoute = routeRegistry.find(request.getRequestURI());

        if (!matchesRoute.isPresent()) {
            outcome = "ROUTE_NOT_FOUND";
            statusCode = HttpStatus.NOT_FOUND.value();

            return error(HttpStatus.NOT_FOUND, "No active route matches",
                    correlationId, null);
        }

        CompiledRoute compiledRoute = matchesRoute.get();
        GatewayRoute gatewayRoute = compiledRoute.getGatewayRoute();

        if (!gatewayRoute.getAllowedMethods().contains(request.getMethod().toUpperCase())) {
            outcome = "METHOD NOT ALLOWED";
            statusCode = HttpStatus.METHOD_NOT_ALLOWED.value();

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.ALLOW, String.join(", ", gatewayRoute.getAllowedMethods()));
            return error(HttpStatus.METHOD_NOT_ALLOWED, "HTTP method is not allowed for this route",
                    correlationId, headers);
        }

        RateLimitResult rateLimit = rateLimitService.check(gatewayRoute,request.getRemoteAddr());

        policyHeaders = rateLimitHeaders(rateLimit);

        if (!rateLimit.isAllowed()){
            rateLimited =  true;
            outcome = "RATE_LIMITED";
            statusCode = HttpStatus.TOO_MANY_REQUESTS.value();

            policyHeaders.set(HttpHeaders.RETRY_AFTER,String.valueOf(rateLimit.getRetryAfterSeconds()));

            return error(HttpStatus.TOO_MANY_REQUESTS, "Rate Limit Exceeded",
                    correlationId,policyHeaders);
        }

        byte[] requestBody = request.getInputStream().readAllBytes();

        String redisKeyForCompletion = null;
        IdempotencyRecord recordToComplete = null;

        if ("POST".equalsIgnoreCase(request.getMethod())
                && gatewayRoute.isIdempotencyEnabled()) {

            String idempotencyKey = request.getHeader("Idempotency-Key");

            if (idempotencyKey == null || idempotencyKey.isBlank()) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "Idempotency-Key header is required",
                        correlationId,
                        null
                );
            }
            String requestHash =
                    idempotencyService.generateRequestHash(requestBody);

            String redisKey = "idempotency:"
                    + gatewayRoute.getOrganizationId()
                    + ":"
                    + gatewayRoute.getId()
                    + ":"
                    + idempotencyKey;

            boolean isNewRequest =
                    idempotencyService.createInProgress(redisKey, requestHash);

            if (isNewRequest) {
                redisKeyForCompletion = redisKey;
                recordToComplete = idempotencyService.getRecord(redisKey);
            }

            if (!isNewRequest) {

                IdempotencyRecord existingRecord =
                        idempotencyService.getRecord(redisKey);

                if (existingRecord == null) {
                    return error(
                            HttpStatus.CONFLICT,
                            "Idempotency request is being processed. Please retry.",
                            correlationId,
                            null
                    );
                }

                if ("IN_PROGRESS".equals(existingRecord.getStatus())) {
                    return error(
                            HttpStatus.CONFLICT,
                            "Request is already in progress",
                            correlationId,
                            null
                    );
                }
                if (!requestHash.equals(existingRecord.getRequestHash())) {
                    return error(
                            HttpStatus.CONFLICT,
                            "Idempotency key already used with a different request payload",
                            correlationId,
                            null
                    );
                }

                if ("COMPLETED".equals(existingRecord.getStatus())) {
                    HttpHeaders cachedHeaders = new HttpHeaders();

                    existingRecord.getResponseHeaders().forEach(cachedHeaders::set);
                    cachedHeaders.set("X-Correlation-ID", correlationId);

                    return ResponseEntity.status(existingRecord.getResponseStatus())
                            .headers(headers -> headers.addAll(cachedHeaders))
                            .body(existingRecord.getResponseBody());
                }
            }
        }
        String targetUrl = buildTargetUrl(compiledRoute, request);

        ResponseEntity<byte[]> targetResponse = restClient
                .method(HttpMethod.valueOf(request.getMethod()))
                .uri(targetUrl)
                .headers(headers -> {
                    java.util.Enumeration<String> headerNames = request.getHeaderNames();

                    while (headerNames.hasMoreElements()) {
                        String headerName = headerNames.nextElement();

                        if (!headerName.equalsIgnoreCase("Host")
                                && !headerName.equalsIgnoreCase("Content-Length")) {
                            headers.set(headerName, request.getHeader(headerName));
                        }
                    }
                    applyRequestHeaderRules(headers, gatewayRoute);
                })
                .body(requestBody)
                .exchange((clientRequest, clientResponse) -> {

                    byte[] responseBody = clientResponse.getBody().readAllBytes();

                    HttpHeaders responseHeaders = new HttpHeaders();
                    clientResponse.getHeaders().forEach(responseHeaders::put);

                    responseHeaders.remove(HttpHeaders.TRANSFER_ENCODING);
                    responseHeaders.remove(HttpHeaders.CONTENT_LENGTH);
                    responseHeaders.remove(HttpHeaders.CONNECTION);

                    return ResponseEntity
                            .status(clientResponse.getStatusCode())
                            .headers(responseHeaders)
                            .body(responseBody);
                });

        if (redisKeyForCompletion != null && recordToComplete != null) {
            idempotencyService.markCompleted(
                    redisKeyForCompletion,
                    recordToComplete,
                    targetResponse
            );
        }
        AnalyticsEventMessage event = AnalyticsEventMessage.builder()
                .organizationId(gatewayRoute.getOrganizationId())
                .routeId(gatewayRoute.getId())
                .method(request.getMethod())
                .requestPath(request.getRequestURI())
                .responseStatus(targetResponse.getStatusCode().value())
                .responseTime((System.nanoTime() - startedAt) / 1_000_000)
                .timestamp(LocalDateTime.now())
                .build();

        analyticsEventProducer.publishEvent(event);
        return targetResponse;
    }

    private String correlationId(HttpServletRequest request){
        String correlationId = request.getHeader("X-Correlation-ID");

        if (correlationId == null || correlationId.trim().isEmpty()){
            return UUID.randomUUID().toString();
        }
        return correlationId;
    }

    public ResponseEntity<byte[]> error(HttpStatus status,
                                        String message,
                                        String correlationId,
                                        HttpHeaders additionalHeaders){

        GatewayErrorResponse response = new GatewayErrorResponse(status.value(), message,
                correlationId, LocalDateTime.now());

        HttpHeaders headers = additionalHeaders == null ? new HttpHeaders() : additionalHeaders;

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Correlation-ID",correlationId);

        return ResponseEntity.status(status).headers(headers)
                .body(objectMapper.writeValueAsString(response).getBytes(StandardCharsets.UTF_8));

    }

    private HttpHeaders rateLimitHeaders(RateLimitResult result){
        HttpHeaders headers = new HttpHeaders();

        if (result.getLimit()>0){
            headers.set("X-RateLimit-Limit", String.valueOf(result.getLimit()));
            headers.set("X-RateLimit-Remaining", String.valueOf(result.getRemaining()));
        }
        return headers;
    }

    private String buildTargetUrl(CompiledRoute compiledRoute,
                                  HttpServletRequest request) {

        GatewayRoute gatewayRoute = compiledRoute.getGatewayRoute();

        String incomingPath = request.getRequestURI();

        String routePrefix = compiledRoute.getSourcePathPrefix();

        String remainingPath = incomingPath.substring(routePrefix.length());

        if (remainingPath.isEmpty()) {
            remainingPath = "/";
        }

        String targetUrl = gatewayRoute.getTargetBaseUrl()
                + gatewayRoute.getTargetPathPrefix().replaceAll("/+$", "")
                + remainingPath;

        if (request.getQueryString() != null) {
            targetUrl += "?" + request.getQueryString();
        }
        System.out.println("Forwarding URL: " + targetUrl);
        return targetUrl;
    }

    private void applyRequestHeaderRules(
            HttpHeaders headers,
            GatewayRoute gatewayRoute) {

        for (HeaderRule rule : gatewayRoute.getHeaderRules()) {

            if (!"REQUEST".equalsIgnoreCase(rule.getDirection())) {
                continue;
            }

            switch (rule.getAction().toUpperCase()) {

                case "ADD":
                    headers.add(rule.getHeaderName(), rule.getHeaderValue());
                    break;

                case "REMOVE":
                    headers.remove(rule.getHeaderName());
                    break;

                case "REPLACE":
                    headers.set(rule.getHeaderName(), rule.getHeaderValue());
                    break;
            }
        }
    }
}

//1. CompiledRoute for incoming HTTP Request

//2. To find Rate Limiting rules and apply it

//3.Idempotency check

//4. Header Rules

//5. Redirect our end point to target

//6. Header Rules on Response

//7. Store Response if idempotency was enabled

//8. Return result to client
