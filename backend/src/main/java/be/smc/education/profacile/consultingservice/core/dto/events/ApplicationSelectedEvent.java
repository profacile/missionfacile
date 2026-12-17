package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

/**
 * Application selected by company event.
 */
public class ApplicationSelectedEvent extends ApplicationEvent {
    public ApplicationSelectedEvent(MissionApplication application) {
        super(application, "APPLICATION_SELECTED");
    }
}
