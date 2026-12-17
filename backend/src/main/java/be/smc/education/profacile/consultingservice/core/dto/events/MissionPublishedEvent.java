package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.Mission;

/**
 * Mission published event.
 */
public class MissionPublishedEvent extends MissionEvent {
    public MissionPublishedEvent(Mission mission) {
        super(mission, "MISSION_PUBLISHED");
    }
}
