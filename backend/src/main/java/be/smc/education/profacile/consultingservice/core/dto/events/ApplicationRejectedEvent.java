package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import lombok.Getter;

/**
 * Application rejected event.
 */
@Getter
public class ApplicationRejectedEvent extends ApplicationEvent {
    private final String reason;

    public ApplicationRejectedEvent(MissionApplication application, String reason) {
        super(application, "APPLICATION_REJECTED");
        this.reason = reason;
    }
}
