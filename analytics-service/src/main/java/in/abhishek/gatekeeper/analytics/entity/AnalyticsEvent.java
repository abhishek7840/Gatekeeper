package in.abhishek.gatekeeper.analytics.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "analytics_events")
public class AnalyticsEvent {

    @Id
    private String id;

    private Long organizationId;

    private Long routeId;

    private String method;

    private String requestPath;

    private Integer responseStatus;

    private Long responseTime;

    private LocalDateTime timestamp;
}