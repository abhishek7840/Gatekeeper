package in.abhishek.gatekeeper.gateway.Service;

import in.abhishek.gatekeeper.gateway.dto.requestDTO.IdempotencyRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

@Service
public class IdempotencyService {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public boolean createInProgress(String key, String requestHash){
        IdempotencyRecord record = new IdempotencyRecord();
        record.setStatus("IN_PROGRESS");
        record.setCreatedAt(LocalDateTime.now());
        record.setRequestHash(requestHash);

        try{
            String value = objectMapper.writeValueAsString(record);

            Boolean created = redisTemplate.opsForValue().setIfAbsent(key,value, Duration.ofMinutes(2));

            return Boolean.TRUE.equals(created);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create idempotency record", e);
        }
    }

    public IdempotencyRecord getRecord(String key) {
        try {
            String value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                return null;
            }

            return objectMapper.readValue(value, IdempotencyRecord.class);

        } catch (Exception e) {
            throw new RuntimeException("Failed to read idempotency record", e);
        }
    }

    public void markCompleted(String key, IdempotencyRecord record, ResponseEntity<byte[]> response){

        try{
            record.setStatus("COMPLETED");
            record.setResponseBody(response.getBody());
            record.setResponseStatus(response.getStatusCode().value());
            record.setCompletedAt(LocalDateTime.now());

            Map<String,String> headers = new HashMap<>();

            response.getHeaders().forEach((headerName, values) ->
                    headers.put(headerName, String.join(",",values)));

            record.setResponseHeaders(headers);

            String value = objectMapper.writeValueAsString(record);
            Duration ttl = response.getStatusCode().is5xxServerError()
                    ? Duration.ofMinutes(2)
                    : Duration.ofHours(24);
            redisTemplate.opsForValue().set(key,value,ttl);
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to complete idempotency record", e);
        }
    }

    public String generateRequestHash(byte[] requestBody){

        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hashByte = messageDigest.digest(requestBody);
            return HexFormat.of().formatHex(hashByte);
        }
        catch (NoSuchAlgorithmException e){
            throw new RuntimeException("Failed to generate request hash", e);
        }
    }
}
