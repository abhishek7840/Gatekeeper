package in.abhishek.gatekeeper.gateway.dto.requestDTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class IdempotencyRecord {
    private String status;

    private String requestHash;

    private Integer responseStatus;

    private byte[] responseBody;

    private Map<String, String> responseHeaders;

    private LocalDateTime createdAt;

    private LocalDateTime completedAt;
}
