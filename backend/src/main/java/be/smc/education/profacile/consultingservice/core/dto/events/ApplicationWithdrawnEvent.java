package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

/**
 * Application withdrawn by consultant event.
 */
public class ApplicationWithdrawnEvent extends ApplicationEvent {
    public ApplicationWithdrawnEvent(MissionApplication application) {
        super(application, "APPLICATION_WITHDRAWN");
    }
}