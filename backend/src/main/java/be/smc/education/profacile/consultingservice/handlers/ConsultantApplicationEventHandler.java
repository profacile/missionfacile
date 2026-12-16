package be.smc.education.profacile.consultingservice.handlers;

import be.smc.education.profacile.consultingservice.core.dto.events.ApplicationAcceptedEvent;
import be.smc.education.profacile.consultingservice.core.dto.events.ApplicationRejectedEvent;
import be.smc.education.profacile.consultingservice.core.dto.events.ApplicationSubmittedEvent;
import be.smc.education.profacile.consultingservice.core.dto.events.ApplicationWithdrawnEvent;
import be.smc.education.profacile.consultingservice.core.service.MissionApplicationService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event handler for consultant application events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ConsultantApplicationEventHandler {

    private final NotificationService notificationService;
    private final MissionApplicationService missionApplicationService;

    @EventListener
    @Async("taskExecutor")
    public void handleApplicationSubmitted(ApplicationSubmittedEvent event) {
        log.info("Handling ApplicationSubmitted event for application: {}", event.getApplicationId());

        // Load the full application
        missionApplicationService.getApplicationById(event.getApplicationId())
                .ifPresent(application -> {
                    // Use high-level notification method
                    notificationService.notifyNewApplication(application);

                    // Send confirmation to consultant using low-level method
                    notificationService.sendEmail(
                            event.getConsultantId(),
                            "APPLICATION_CONFIRMATION",
                            Map.of(
                                    "applicationId", event.getApplicationId().toString(),
                                    "missionId", event.getMissionId().toString(),
                                    "missionTitle", application.getMission() != null ?
                                            application.getMission().getTitle() : "Unknown"
                            )
                    );

                    // Push notification to consultant
                    notificationService.sendPush(
                            event.getConsultantId(),
                            "Application Submitted",
                            "Your application has been submitted successfully."
                    );
                });
    }

    @EventListener
    @Async("taskExecutor")
    public void handleApplicationAcceptedByConsultant(ApplicationAcceptedEvent event) {
        log.info("Handling ApplicationAcceptedByConsultant event for application: {}",
                event.getApplicationId());

        // Urgent notification to company
        notificationService.sendEmail(
                event.getCompanyId(),
                "CONSULTANT_ACCEPTED_APPLICATION",
                Map.of(
                        "applicationId", event.getApplicationId().toString(),
                        "consultantId", event.getConsultantId().toString(),
                        "missionId", event.getMissionId().toString()
                )
        );

        // Urgent push notification
        notificationService.sendPush(
                event.getCompanyId(),
                "Consultant available!",
                "A consultant has accepted your mission. You can now select them."
        );
    }

    @EventListener
    @Async("taskExecutor")
    public void handleApplicationRejected(ApplicationRejectedEvent event) {
        log.info("Handling ApplicationRejected event for application: {}", event.getApplicationId());

        // Notification to consultant
        notificationService.sendEmail(
                event.getConsultantId(),
                "APPLICATION_REJECTED",
                Map.of(
                        "applicationId", event.getApplicationId().toString(),
                        "missionId", event.getMissionId().toString(),
                        "reason", event.getReason() != null ? event.getReason() : "No reason provided"
                )
        );

        // Optional: Push notification
        notificationService.sendPush(
                event.getConsultantId(),
                "Application Update",
                "Your application has been reviewed."
        );
    }

    @EventListener
    @Async("taskExecutor")
    public void handleApplicationWithdrawn(ApplicationWithdrawnEvent event) {
        log.info("Handling ApplicationWithdrawn event for application: {}", event.getApplicationId());

        // Notification to company
        notificationService.sendEmail(
                event.getCompanyId(),
                "APPLICATION_WITHDRAWN",
                Map.of(
                        "applicationId", event.getApplicationId().toString(),
                        "consultantId", event.getConsultantId().toString(),
                        "missionId", event.getMissionId().toString()
                )
        );

        // Push notification to company
        notificationService.sendPush(
                event.getCompanyId(),
                "Application Withdrawn",
                "A consultant has withdrawn their application."
        );
    }
}