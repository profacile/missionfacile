package be.smc.education.profacile.consultingservice.core.dto.records;

/**
 * Statistics by domain.
 */
public record DomainStats(
        String domainName,
        int missionCount,
        double averageDailyRate,
        double averageRating,
        int consultantCount
) {
}
