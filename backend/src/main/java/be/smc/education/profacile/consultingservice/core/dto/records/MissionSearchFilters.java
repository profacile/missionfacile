package be.smc.education.profacile.consultingservice.core.dto.records;

import be.smc.education.profacile.consultingservice.core.entity.enums.SeniorityLevel;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;

import java.math.BigDecimal;
import java.util.List;

/**
 * Search filters for missions (company/public view).
 */
public record MissionSearchFilters(
        String domain,
        SeniorityLevel seniorityLevel,
        WorkMode workMode,
        String city,
        BigDecimal minDailyRate,
        BigDecimal maxDailyRate,
        List<String> requiredSkills,
        Integer minDuration,
        Integer maxDuration
) {
}
