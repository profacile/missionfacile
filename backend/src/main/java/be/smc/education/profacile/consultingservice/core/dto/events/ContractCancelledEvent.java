package be.smc.education.profacile.consultingservice.core.dto.events;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ContractCancelledEvent {
    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private UUID contractId;
    private Long companyId;
    private Long consultantId;
    private String reason;
    private LocalDateTime cancelledAt;
}