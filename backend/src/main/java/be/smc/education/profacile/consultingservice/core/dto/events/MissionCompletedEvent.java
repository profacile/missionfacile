package be.smc.education.profacile.consultingservice.core.dto.events;


import be.smc.education.profacile.consultingservice.core.entity.Mission;

/**
 * Mission completed event.
 */
public class MissionCompletedEvent extends MissionEvent {
    public MissionCompletedEvent(Mission mission) {
        super(mission, "MISSION_COMPLETED");
    }
}
