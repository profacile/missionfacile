package be.smc.education.profacile.consultingservice.core.dto.publisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Kafka implementation of event publisher.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String DEFAULT_TOPIC = "consulting-events";

    @Override
    public void publishEvent(Object event) {
        publishEvent(DEFAULT_TOPIC, event);
    }

    @Override
    public void publishEvent(String topic, Object event) {
        try {
            kafkaTemplate.send(topic, event);
            log.info("📤 Published event to topic {}: {}", topic, event.getClass().getSimpleName());
        } catch (Exception e) {
            log.error("❌ Failed to publish event to topic {}", topic, e);
        }
    }

    @Override
    public void publishEvent(String topic, String key, Object event) {
        try {
            kafkaTemplate.send(topic, key, event);
            log.info("📤 Published event to topic {} with key {}: {}",
                    topic, key, event.getClass().getSimpleName());
        } catch (Exception e) {
            log.error("❌ Failed to publish event to topic {} with key {}", topic, key, e);
        }
    }
}
