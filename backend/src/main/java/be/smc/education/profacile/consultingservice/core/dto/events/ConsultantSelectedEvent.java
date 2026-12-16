package be.smc.education.profacile.consultingservice.core.dto.events;



import be.smc.education.profacile.consultingservice.core.entity.Mission;
import lombok.Getter;

import java.util.UUID;

/**
 * Consultant selected event.
 */
@Getter
public class ConsultantSelectedEvent extends MissionEvent {
    private final UUID consultantId;
    private final UUID applicationId;

    public ConsultantSelectedEvent(Mission mission, UUID consultantId, UUID applicationId) {
        super(mission, "CONSULTANT_SELECTED");
        this.consultantId = consultantId;
        this.applicationId = applicationId;
    }
}
