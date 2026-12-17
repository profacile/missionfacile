package be.smc.education.profacile.consultingservice.core.service.client;

import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

import java.util.Map;
import java.util.UUID;

/**
 * Unified Notification Service - handles both direct notifications and event publishing
 */
public interface NotificationService {

    // ========== Direct Notifications (low-level) ==========

    /**
     * Send email using a template
     */
    void sendEmail(UUID userId, String templateId, Object data);

    /**
     * Send push notification
     */
    void sendPush(UUID userId, String title, String message);

    /**
     * Send SMS notification
     */
    void sendSms(UUID userId, String message);


    // ========== Business Event Notifications (high-level) ==========

    /**
     * Notify when a mission is published
     * Publishes event to Kafka for notification service to handle
     */
    void notifyMissionPublished(Mission mission);

    /**
     * Notify when mission starts
     */
    void notifyMissionStarted(Mission mission);

    /**
     * Notify when mission is completed
     */
    void notifyMissionCompleted(Mission mission);

    /**
     * Notify company when new application is received
     */
    void notifyNewApplication(MissionApplication application);

    /**
     * Notify consultant when selected for a mission
     */
    void notifyConsultantSelected(MissionApplication application);

    /**
     * Notify when consultant is rated
     */
    void notifyConsultantRated(ConsultantRating rating);


    void notifyRatingResponseAdded(ConsultantRating savedRating);

    void sendEmailNotification(Long userId, String templateId, Object data);

    void sendEmailNotification(Long userId, String templateId, Map<String, Object> data);
    void sendPushNotification(Long userId, String title, String message);
    void sendSmsNotification(Long userId, String message);
}