package in.abhishek.gatekeeper.analytics.event;

import in.abhishek.gatekeeper.analytics.entity.AnalyticsEvent;
import in.abhishek.gatekeeper.analytics.service.AnalyticsEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AnalyticsEventConsumer {

    private final AnalyticsEventService analyticsEventService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "gateway-analytics-events",
            groupId = "analytics-service-group"
    )
    public void consume(String message) throws Exception {

        AnalyticsEvent event =
                objectMapper.readValue(message, AnalyticsEvent.class);

        analyticsEventService.saveEvent(event);

        System.out.println("Analytics event saved: " + event);
    }
}
