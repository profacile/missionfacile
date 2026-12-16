package be.smc.education.profacile.consultingservice.core.dto.records;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;

/**
 * Status count record for repository queries.
 */
public record StatusCount(
        MissionStatus status,
        Long count
) {
}
