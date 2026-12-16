package be.smc.education.profacile.consultingservice.core.dto.events;


import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;

/**
 * Application accepted by consultant event.
 */
public class ApplicationAcceptedEvent extends ApplicationEvent {
    public ApplicationAcceptedEvent(MissionApplication application) {
        super(application, "APPLICATION_ACCEPTED");
    }
}
