package be.smc.education.profacile.consultingservice.core.dto.records;


import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;

import java.util.Map;


/**
 * Global mission statistics.
 */
public record MissionStatistics(
        long totalMissions,
        long activeMissions,
        long completedMissions,
        double averageDailyRate,
        double completionRate,
        Map<MissionStatus, Long> statusDistribution
) {
}


