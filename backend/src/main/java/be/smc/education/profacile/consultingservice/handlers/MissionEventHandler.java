package be.smc.education.profacile.consultingservice.handlers;

import be.smc.education.profacile.consultingservice.core.dto.events.mission.*;
import be.smc.education.profacile.consultingservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event handler for mission-related events in Consulting Service
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MissionEventHandler {

    private final NotificationService notificationService;

    @EventListener
    @Async("taskExecutor")
    public void handleMissionCreated(MissionCreatedEvent event) {
        log.info("Handling MissionCreated event for mission: {}", event.getAggregateId());

        // Notification to company
        notificationService.sendEmailNotification(
                event.getCompanyId(),
                "MISSION_CREATED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "domain", event.getDomain(),
                        "startDate", event.getStartDate()
                )
        );
    }

    @EventListener
    @Async("taskExecutor")
    public void handleMissionPublished(MissionPublishedEvent event) {
        log.info("Handling MissionPublished event for mission: {}", event.getAggregateId());

        // Notification to company
        notificationService.sendEmailNotification(
                event.getCompanyId(),
                "MISSION_PUBLISHED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "domain", event.getDomain(),
                        "deadline", event.getDeadline(),
                        "publishedAt", event.getPublishedAt()
                )
        );

        // Push notification
        notificationService.sendPushNotification(
                event.getCompanyId(),
                "Mission published!",
                "Your mission '" + event.getTitle() + "' is now visible to consultants."
        );
    }

    @EventListener
    @Async("bookingTaskExecutor")
    public void handleConsultantSelected(ConsultantSelectedEvent event) {
        log.info("Handling ConsultantSelected event for mission: {}", event.getAggregateId());

        // Notification to company
        notificationService.sendEmailNotification(
                event.getCompanyId(),
                "CONSULTANT_SELECTED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "consultantId", event.getConsultantId(),
                        "applicationId", event.getApplicationId(),
                        "agreedRate", event.getAgreedDailyRate(),
                        "title", event.getTitle()
                )
        );

        // Notification to selected consultant
        notificationService.sendEmailNotification(
                event.getConsultantId(),
                "YOU_WERE_SELECTED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "companyId", event.getCompanyId(),
                        "agreedRate", event.getAgreedDailyRate()
                )
        );

        // Push notifications
        notificationService.sendPushNotification(
                event.getConsultantId(),
                "Congratulations!",
                "You have been selected for the mission '" + event.getTitle() + "'!"
        );
    }

    @EventListener
    @Async("taskExecutor")
    public void handleMissionCancelled(MissionCancelledEvent event) {
        log.info("Handling MissionCancelled event for mission: {}", event.getAggregateId());

        // Notification to company
        notificationService.sendEmailNotification(
                event.getCompanyId(),
                "MISSION_CANCELLED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "reason", event.getReason(),
                        "cancelledAt", event.getCancelledAt()
                )
        );

        // If consultant was selected, notify them
        if (event.getConsultantId() != null) {
            notificationService.sendEmailNotification(
                    event.getConsultantId(),
                    "MISSION_CANCELLED_CONSULTANT",
                    Map.of(
                            "missionId", event.getAggregateId(),
                            "title", event.getTitle(),
                            "reason", event.getReason()
                    )
            );
        }
    }

    @EventListener
    @Async("taskExecutor")
    public void handleMissionCompleted(MissionCompletedEvent event) {
        log.info("Handling MissionCompleted event for mission: {}", event.getAggregateId());

        // Notification to company
        notificationService.sendEmailNotification(
                event.getCompanyId(),
                "MISSION_COMPLETED",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "completedAt", event.getCompletedAt(),
                        "totalDaysWorked", event.getTotalDaysWorked()
                )
        );

        // Notification to consultant
        notificationService.sendEmailNotification(
                event.getConsultantId(),
                "MISSION_COMPLETED_CONSULTANT",
                Map.of(
                        "missionId", event.getAggregateId(),
                        "title", event.getTitle(),
                        "completedAt", event.getCompletedAt()
                )
        );

        // Request rating
        notificationService.sendPushNotification(
                event.getCompanyId(),
                "Mission completed",
                "Please rate your experience with the consultant!"
        );
    }
}