package be.smc.education.profacile.consultingservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuration for scheduled tasks.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
    // Scheduled tasks will be defined in service classes
}
