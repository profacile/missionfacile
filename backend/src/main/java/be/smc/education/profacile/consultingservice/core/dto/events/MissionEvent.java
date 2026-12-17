package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.Mission;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base mission event.
 */
@Getter
@RequiredArgsConstructor
public abstract class MissionEvent {
    private final UUID missionId;
    private final String eventType;
    private final LocalDateTime occurredAt;
    private final Mission mission;

    protected MissionEvent(Mission mission, String eventType) {
        this.mission = mission;
        this.missionId = mission.getId();
        this.eventType = eventType;
        this.occurredAt = LocalDateTime.now();
    }
}
