package be.smc.education.profacile.consultingservice.handlers;

import be.smc.education.profacile.consultingservice.core.dto.events.rating.MissionRatingSubmittedEvent;
import be.smc.education.profacile.consultingservice.service.NotificationService;
import be.smc.education.profacile.consultingservice.service.ConsultantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event handler for mission rating events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MissionRatingEventHandler {

    private final NotificationService notificationService;
    private final ConsultantService consultantService;

    @EventListener
    @Async
    public void handleMissionRatingSubmitted(MissionRatingSubmittedEvent event) {
        log.info("Handling MissionRatingSubmitted event for rating: {}", event.getRatingId());
        
        // Notification to consultant
        notificationService.sendEmailNotification(
            event.getConsultantId(),
            "NEW_RATING_RECEIVED",
            Map.of(
                "ratingId", event.getRatingId(),
                "missionId", event.getMissionId(),
                "overallRating", event.getOverallRating(),
                "wouldRecommend", event.getWouldRecommend(),
                "companyId", event.getCompanyId()
            )
        );

        // Push notification to consultant
        String message = event.getWouldRecommend() ? 
            "Congratulations! You received a positive rating (" + event.getOverallRating() + "/5)" :
            "You received a new rating (" + event.getOverallRating() + "/5)";
            
        notificationService.sendPushNotification(
            event.getConsultantId(),
            "New rating",
            message
        );

        // Update consultant's average rating
        try {
            consultantService.updateConsultantRating(
                event.getConsultantId(), 
                event.getOverallRating().doubleValue()
            );
        } catch (Exception e) {
            log.error("Failed to update consultant rating", e);
        }

        // Thank you notification to company
        notificationService.sendEmailNotification(
            event.getCompanyId(),
            "RATING_THANK_YOU",
            Map.of(
                "ratingId", event.getRatingId(),
                "consultantId", event.getConsultantId()
            )
        );
    }
}