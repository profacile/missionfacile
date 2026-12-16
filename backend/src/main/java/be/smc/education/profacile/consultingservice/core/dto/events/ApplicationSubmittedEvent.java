package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

/**
 * Application submitted event.
 */
public class ApplicationSubmittedEvent extends ApplicationEvent {
    public ApplicationSubmittedEvent(MissionApplication application) {
        super(application, "APPLICATION_SUBMITTED");
    }
}
