package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;

/**
 * Domain rate analysis from repository.
 */
public record DomainRateAnalysis(
        String domainName,
        Long missionCount,
        Double averageDailyRateMax
) {
    public int getMissionCountAsInt() {
        return missionCount != null ? missionCount.intValue() : 0;
    }

    public BigDecimal getAverageDailyRateMaxAsBigDecimal() {
        return averageDailyRateMax != null ?
                BigDecimal.valueOf(averageDailyRateMax) : BigDecimal.ZERO;
    }
}
