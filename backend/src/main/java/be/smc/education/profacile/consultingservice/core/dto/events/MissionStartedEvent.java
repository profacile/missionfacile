package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.Mission;

/**
 * Mission started event.
 */
public class MissionStartedEvent extends MissionEvent {
    public MissionStartedEvent(Mission mission) {
        super(mission, "MISSION_STARTED");
    }
}
