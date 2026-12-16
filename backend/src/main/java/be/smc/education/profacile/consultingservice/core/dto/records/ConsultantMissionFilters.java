package be.smc.education.profacile.consultingservice.core.dto.records;

import be.smc.education.profacile.consultingservice.core.entity.enums.SeniorityLevel;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;

import java.math.BigDecimal;
import java.util.List;

/**
 * Filters for consultant mission search.
 */
public record ConsultantMissionFilters(
        List<String> skills,
        List<String> domains,
        BigDecimal minDailyRate,
        BigDecimal maxDailyRate,
        List<WorkMode> workModes,
        String city,
        SeniorityLevel seniorityLevel,
        Integer minDuration,
        Integer maxDuration,
        Boolean remoteOnly
) {
}
