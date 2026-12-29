package in.abhishek.gatekeeper.gateway.event;

import in.abhishek.gatekeeper.gateway.event.AnalyticsEventMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class AnalyticsEventProducer {

    private static final String TOPIC = "gateway-analytics-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishEvent(AnalyticsEventMessage event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, message);
        } catch (JacksonException e) {
            throw new RuntimeException("Failed to serialize analytics event", e);
        }
    }
}