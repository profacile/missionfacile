package be.smc.education.profacile.consultingservice.core.dto.records;

import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Daily statistics for reports.
 */
@Builder
public record DailyStats(
        LocalDateTime date,
        Long missionsCreated,
        Long missionsPublished,
        Long applicationsReceived
) {
}
