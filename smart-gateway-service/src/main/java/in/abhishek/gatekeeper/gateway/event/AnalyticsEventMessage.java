package in.abhishek.gatekeeper.gateway.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsEventMessage {

    private Long organizationId;

    private Long routeId;

    private String method;

    private String requestPath;

    private Integer responseStatus;

    private Long responseTime;

    private LocalDateTime timestamp;
}
