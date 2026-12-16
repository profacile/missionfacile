package be.smc.education.profacile.consultingservice.core.service.client.impl;

import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Kafka Topics
    private static final String TOPIC_DIRECT_NOTIFICATIONS = "notifications.direct";
    private static final String TOPIC_MISSION_PUBLISHED = "mission.published";
    private static final String TOPIC_MISSION_STARTED = "mission.started";
    private static final String TOPIC_MISSION_COMPLETED = "mission.completed";
    private static final String TOPIC_APPLICATION_SUBMITTED = "mission.application.submitted";
    private static final String TOPIC_CONSULTANT_SELECTED = "mission.consultant.selected";
    private static final String TOPIC_CONSULTANT_RATED = "consultant.rated";

    // ========== Direct Notifications (Low-level API) ==========

    @Override
    @Async
    public void sendEmail(UUID userId, String templateId, Object data) {
        DirectNotification notification = DirectNotification.builder()
                .userId(userId)
                .type("EMAIL")
                .templateId(templateId)
                .data(convertToMap(data))
                .language("fr")
                .build();

        sendDirectNotification(notification);
    }

    @Override
    @Async
    public void sendPush(UUID userId, String title, String message) {
        DirectNotification notification = DirectNotification.builder()
                .userId(userId)
                .type("PUSH")
                .title(title)
                .message(message)
                .urgent(false)
                .build();

        sendDirectNotification(notification);
    }

    @Override
    @Async
    public void sendSms(UUID userId, String message) {
        DirectNotification notification = DirectNotification.builder()
                .userId(userId)
                .type("SMS")
                .message(message)
                .urgent(true)
                .build();

        sendDirectNotification(notification);
    }

    @Override
    public void sendEmailNotification(Long userId, String templateId, Object data) {
        if (userId != null) {
            sendEmail(UUID.fromString(userId.toString()), templateId, data);
        }
    }


    @Override
    public void sendEmailNotification(Long userId, String templateId, Map<String, Object> data) {
        if (userId != null) {
            sendEmail(UUID.fromString(userId.toString()), templateId, data);
        }
    }

    @Override
    public void sendPushNotification(Long userId, String title, String message) {
        if (userId != null) {
            sendPush(UUID.fromString(userId.toString()), title, message);
        }
    }

    @Override
    public void sendSmsNotification(Long userId, String message) {
        if (userId != null) {
            sendSms(UUID.fromString(userId.toString()), message);
        }
    }

    private void sendDirectNotification(DirectNotification notification) {
        try {
            kafkaTemplate.send(TOPIC_DIRECT_NOTIFICATIONS, notification.getUserId().toString(), notification);
            log.info("📬 Sent {} notification to user: {} (template: {})",
                    notification.getType(), notification.getUserId(), notification.getTemplateId());
        } catch (Exception e) {
            log.error("❌ Failed to send notification to user: {}", notification.getUserId(), e);
        }
    }

    // ========== Business Event Notifications (High-level API) ==========

    @Override
    @Async
    public void notifyMissionPublished(Mission mission) {
        try {
            MissionPublishedEvent event = MissionPublishedEvent.builder()
                    .missionId(mission.getId())
                    .title(mission.getTitle())
                    .companyId(mission.getCompanyId())
                    .companyName(mission.getCompanyName())
                    .requiredSkills(mission.getRequiredSkills())
                    .minRate(mission.getMinRate())
                    .maxRate(mission.getMaxRate())
                    .currency(mission.getCurrency())
                    .city(mission.getCity())
                    .workMode(mission.getWorkMode().name())
                    .publishedAt(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(TOPIC_MISSION_PUBLISHED, mission.getId().toString(), event);
            log.info("📢 Published mission event: {}", mission.getId());
        } catch (Exception e) {
            log.error("❌ Failed to publish mission event: {}", mission.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyMissionStarted(Mission mission) {
        try {
            MissionLifecycleEvent event = buildMissionLifecycleEvent(mission, "STARTED");
            kafkaTemplate.send(TOPIC_MISSION_STARTED, mission.getId().toString(), event);
            log.info("🚀 Mission started event: {}", mission.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send mission started event: {}", mission.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyMissionCompleted(Mission mission) {
        try {
            MissionLifecycleEvent event = buildMissionLifecycleEvent(mission, "COMPLETED");
            kafkaTemplate.send(TOPIC_MISSION_COMPLETED, mission.getId().toString(), event);
            log.info("✅ Mission completed event: {}", mission.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send mission completed event: {}", mission.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyNewApplication(MissionApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .applicationId(application.getId())
                    .missionId(application.getMission().getId())
                    .consultantId(application.getConsultantId())
                    .consultantName(application.getConsultantName())
                    .companyId(application.getMission().getCompanyId())
                    .proposedRate(application.getProposedRate())
                    .eventType("SUBMITTED")
                    .occurredAt(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(TOPIC_APPLICATION_SUBMITTED, application.getId().toString(), event);
            log.info("📝 New application event: {}", application.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send application event: {}", application.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyConsultantSelected(MissionApplication application) {
        try {
            ApplicationEvent event = ApplicationEvent.builder()
                    .applicationId(application.getId())
                    .missionId(application.getMission().getId())
                    .consultantId(application.getConsultantId())
                    .consultantName(application.getConsultantName())
                    .companyId(application.getMission().getCompanyId())
                    .eventType("SELECTED")
                    .occurredAt(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(TOPIC_CONSULTANT_SELECTED, application.getId().toString(), event);
            log.info("🎉 Consultant selected event: {}", application.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send consultant selected event: {}", application.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyConsultantRated(ConsultantRating rating) {
        try {
            ConsultantRatedEvent event = ConsultantRatedEvent.builder()
                    .ratingId(rating.getId())
                    .consultantId(rating.getConsultantId())
                    .clientId(rating.getClientId())
                    .missionId(rating.getMission().getId())
                    .overallRating(rating.getOverallRating())
                    .title(rating.getTitle())
                    .comment(rating.getDetailedComment())
                    .wouldRecommend(rating.getWouldRecommend())
                    .wouldHireAgain(rating.getWouldHireAgain())
                    .isPublished(rating.getIsPublished())
                    .ratedAt(LocalDateTime.now())
                    .build();

            kafkaTemplate.send(TOPIC_CONSULTANT_RATED, rating.getConsultantId().toString(), event);
            log.info("⭐ Consultant rated event: {}", rating.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send consultant rated event: {}", rating.getId(), e);
        }
    }

    @Override
    @Async
    public void notifyRatingResponseAdded(ConsultantRating rating) {
        try {
            DirectNotification notification = DirectNotification.builder()
                    .userId(rating.getClientId())
                    .type("EMAIL")
                    .templateId("RATING_RESPONSE_ADDED")
                    .data(Map.of(
                            "ratingId", rating.getId(),
                            "consultantId", rating.getConsultantId(),
                            "response", rating.getConsultantResponse()
                    ))
                    .language("fr")
                    .build();

            sendDirectNotification(notification);
            log.info("📧 Rating response notification sent for rating: {}", rating.getId());
        } catch (Exception e) {
            log.error("❌ Failed to send rating response notification: {}", rating.getId(), e);
        }
    }


    // ========== Helper Methods ==========

    private MissionLifecycleEvent buildMissionLifecycleEvent(Mission mission, String eventType) {
        return MissionLifecycleEvent.builder()
                .missionId(mission.getId())
                .title(mission.getTitle())
                .companyId(mission.getCompanyId())
                .consultantId(mission.getSelectedConsultantId())
                .eventType(eventType)
                .occurredAt(LocalDateTime.now())
                .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> convertToMap(Object data) {
        if (data instanceof Map) {
            return (Map<String, Object>) data;
        }
        return new HashMap<>();
    }

    // ========== Event DTOs ==========

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DirectNotification {
        private UUID userId;
        private String type; // EMAIL, PUSH, SMS
        private String templateId;
        private String title;
        private String message;
        private Map<String, Object> data;
        private String language;
        private Boolean urgent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MissionPublishedEvent {
        private UUID missionId;
        private String title;
        private UUID companyId;
        private String companyName;
        private Set<String> requiredSkills;
        private BigDecimal minRate;
        private BigDecimal maxRate;
        private String currency;
        private String city;
        private String workMode;
        private LocalDateTime publishedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MissionLifecycleEvent {
        private UUID missionId;
        private String title;
        private UUID companyId;
        private UUID consultantId;
        private String eventType; // STARTED, COMPLETED
        private LocalDateTime occurredAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplicationEvent {
        private UUID applicationId;
        private UUID missionId;
        private UUID consultantId;
        private String consultantName;
        private UUID companyId;
        private BigDecimal proposedRate;
        private String eventType; // SUBMITTED, SELECTED
        private LocalDateTime occurredAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConsultantRatedEvent {
        private UUID ratingId;
        private UUID consultantId;
        private UUID clientId;
        private UUID missionId;
        private BigDecimal overallRating;
        private String title;
        private String comment;
        private Boolean wouldRecommend;
        private Boolean wouldHireAgain;
        private Boolean isPublished;
        private LocalDateTime ratedAt;
    }
}