package be.smc.education.profacile.consultingservice.core.dto.records;

import java.util.List;
import java.util.Map;

/**
 * Trend analysis record.
 */
public record MissionTrendsAnalysis(
        double growthRate,
        List<String> trendingDomains,
        List<String> decliningDomains,
        Map<String, Double> dailyRateTrends
) {
}
