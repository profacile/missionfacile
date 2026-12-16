package be.smc.education.profacile.consultingservice.core.dto.events;

import be.smc.education.profacile.consultingservice.core.entity.MissionApplication;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base application event.
 */
@Getter
public abstract class ApplicationEvent {
    private final UUID applicationId;
    private final UUID missionId;
    private final UUID consultantId;
    private final UUID companyId;
    private final BigDecimal proposedRate;
    private final String eventType;
    private final LocalDateTime occurredAt;

    protected ApplicationEvent(MissionApplication application, String eventType) {
        this.applicationId = application.getId();
        this.missionId = application.getMission() != null ? application.getMission().getId() : null;
        this.consultantId = application.getConsultantId();
        this.companyId = application.getMission() != null ? application.getMission().getCompanyId() : null;
        this.proposedRate = application.getProposedRate();
        this.eventType = eventType;
        this.occurredAt = LocalDateTime.now();
    }
}