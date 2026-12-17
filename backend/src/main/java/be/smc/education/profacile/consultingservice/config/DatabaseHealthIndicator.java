package be.smc.education.profacile.consultingservice.config;

import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom health indicator for database connectivity.
 */
@Component
@RequiredArgsConstructor
public class DatabaseHealthIndicator implements HealthIndicator {

    private final MissionRepository missionRepository;

    @Override
    public Health health() {
        try {
            long count = missionRepository.count();
            return Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("missionCount", count)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
