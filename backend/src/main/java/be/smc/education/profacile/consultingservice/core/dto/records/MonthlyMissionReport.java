package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Monthly mission report.
 */
public record MonthlyMissionReport(
        int year,
        int month,
        long missionsCreated,
        long missionsCompleted,
        BigDecimal totalBudget,
        Map<String, Long> domainDistribution,
        List<DailyStats> dailyStats
) {
}
