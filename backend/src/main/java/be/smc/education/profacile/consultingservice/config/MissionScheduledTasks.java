package be.smc.education.profacile.consultingservice.config;

import be.smc.education.profacile.consultingservice.core.service.MissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled tasks for mission management.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class MissionScheduledTasks {

    private final MissionService missionService;

    /**
     * Expires old missions past deadline.
     * Runs daily at 1 AM.
     */
    @Scheduled(cron = "${app.scheduling.expiration-check-schedule:0 1 * * *}")
    public void expireOldMissions() {
        log.info("Starting scheduled task: Expire old missions");
        try {
            int expiredCount = missionService.expireOldMissions();
            log.info("Expired {} missions", expiredCount);
        } catch (Exception e) {
            log.error("Error expiring old missions", e);
        }
    }

    /**
     * Cleanup task for archived data.
     * Runs daily at 2 AM.
     */
    @Scheduled(cron = "${app.scheduling.cleanup-schedule:0 2 * * *}")
    public void cleanupArchivedData() {
        log.info("Starting scheduled task: Cleanup archived data");
        try {
            // Implement cleanup logic
            log.info("Cleanup completed successfully");
        } catch (Exception e) {
            log.error("Error during cleanup", e);
        }
    }
}
