package be.smc.education.profacile.consultingservice.core.dto.publisher;

/**
 * Interface for publishing domain events to Kafka.
 */
public interface EventPublisher {

    /**
     * Publishes an event to Kafka.
     */
    void publishEvent(Object event);

    /**
     * Publishes an event to a specific topic.
     */
    void publishEvent(String topic, Object event);

    /**
     * Publishes an event with a specific key.
     */
    void publishEvent(String topic, String key, Object event);
}
