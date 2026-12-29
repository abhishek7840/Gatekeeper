package in.abhishek.gatekeeper.gateway.Client;

import in.abhishek.gatekeeper.gateway.dto.requestDTO.LoginRequest;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.GatewayRoute;
import in.abhishek.gatekeeper.gateway.dto.responseDTO.LoginResponse;
import org.apache.kafka.common.errors.ThrottlingQuotaExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.List;

@Component
public class ManagementApiClient {

    private final RestClient restClient;
    private final String username;
    private final String password;
    private final DefaultAuthenticationEventPublisher authenticationEventPublisher;
    private String token;
    private Instant expiresAt;

    public ManagementApiClient(@Value("${management.api.base-url}")String baseUrl,
                               @Value("${management.api.username}")String username,
                               @Value("${management.api.password}")String password, DefaultAuthenticationEventPublisher authenticationEventPublisher){
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.username = username;
        this.password = password;
        this.authenticationEventPublisher = authenticationEventPublisher;
    }

    public List<GatewayRoute> fetchActiveRoutes(){
        ensureToken();
        try {
            return requestRoute();
        }
        catch (HttpClientErrorException exception){
            if (exception.getStatusCode() != HttpStatus.UNAUTHORIZED){
                throw exception;
            }
            authenticate();
            return requestRoute();
        }
    }

    private synchronized void ensureToken(){
        if(token == null || expiresAt == null || Instant.now().plusSeconds(30).isAfter(expiresAt)){
            authenticate();
        }
    }

    private synchronized void authenticate(){
        LoginResponse response = restClient.post()
                .uri("/api/auth/login")
                .body(new LoginRequest(username,password))
                .retrieve()
                .body(LoginResponse.class);

        if (response == null || response.getToken() == null || !"GATEWAY_SERVICE".equals(response.getRole())){
            throw new IllegalStateException("API Management did not recieve the valid token");
        }

        token = response.getToken();
        expiresAt = Instant.now().plusSeconds(response.getExpiresInSeconds());
    }

    private List<GatewayRoute> requestRoute(){

        return restClient.get()
                .uri("/api/gateway/routes")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<GatewayRoute>>() { });

    }
}
