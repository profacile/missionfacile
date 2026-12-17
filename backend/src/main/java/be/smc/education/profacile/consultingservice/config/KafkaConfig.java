package be.smc.education.profacile.consultingservice.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.ProducerListener;
import org.springframework.kafka.support.SendResult;

/**
 * Kafka configuration for event publishing.
 */
@Configuration
@Slf4j
public class KafkaConfig {

    @Value("${app.kafka.enabled:true}")
    private boolean kafkaEnabled;

    @Value("${app.kafka.auto-create-topics:true}")
    private boolean autoCreateTopics;

    // ========================================
    // TOPIC DEFINITIONS
    // ========================================

    @Bean
    public NewTopic missionPublishedTopic() {
        return TopicBuilder.name("mission.published")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic consultantSelectedTopic() {
        return TopicBuilder.name("mission.consultant.selected")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic missionStartedTopic() {
        return TopicBuilder.name("mission.started")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic missionCompletedTopic() {
        return TopicBuilder.name("mission.completed")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic missionCancelledTopic() {
        return TopicBuilder.name("mission.cancelled")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic applicationSubmittedTopic() {
        return TopicBuilder.name("mission.application.submitted")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic applicationAcceptedTopic() {
        return TopicBuilder.name("mission.application.accepted")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic applicationRejectedTopic() {
        return TopicBuilder.name("mission.application.rejected")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationsTopic() {
        return TopicBuilder.name("notifications")
                .partitions(5)
                .replicas(1)
                .build();
    }

    /**
     * Kafka callback listener for monitoring.
     */
    @Bean
    public ProducerListener<String, Object> kafkaProducerListener() {
        return new ProducerListener<>() {
            @Override
            public void onSuccess(ProducerRecord<String, Object> producerRecord, RecordMetadata recordMetadata) {
                log.debug("✅ Kafka message sent successfully - Topic: {}, Partition: {}, Offset: {}",
                        producerRecord.topic(), recordMetadata.partition(), recordMetadata.offset());
            }

            @Override
            public void onError(ProducerRecord<String, Object> producerRecord, RecordMetadata recordMetadata, Exception exception) {
                log.error("❌ Kafka message send failed - Topic: {}, Partition: {}",
                        producerRecord.topic(), recordMetadata != null ? recordMetadata.partition() : "unknown", exception);
            }
        };
    }
}
