package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Company mission statistics.
 */
public record CompanyMissionStats(
        UUID companyId,
        long totalMissions,
        long activeMissions,
        long completedMissions,
        double averageRating,
        BigDecimal totalSpent
) {
}
