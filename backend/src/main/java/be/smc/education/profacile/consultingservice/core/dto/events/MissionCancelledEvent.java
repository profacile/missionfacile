package be.smc.education.profacile.consultingservice.core.dto.events;


import be.smc.education.profacile.consultingservice.core.entity.Mission;
import lombok.Getter;

/**
 * Mission cancelled event.
 */
@Getter
public class MissionCancelledEvent extends MissionEvent {
    private final String reason;

    public MissionCancelledEvent(Mission mission, String reason) {
        super(mission, "MISSION_CANCELLED");
        this.reason = reason;
    }
}
