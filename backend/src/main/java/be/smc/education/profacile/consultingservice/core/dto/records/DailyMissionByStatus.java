package be.smc.education.profacile.consultingservice.core.dto.records;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;

import java.time.LocalDateTime;

/**
 * Daily mission by status.
 */
public record DailyMissionByStatus(
        LocalDateTime date,
        MissionStatus status,
        Long missionCount
) {
}
