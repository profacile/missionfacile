package be.smc.education.profacile.consultingservice.core.dto.events;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ContractCreatedEvent {
    private String eventId;
    private String eventType;
    private LocalDateTime timestamp;
    private UUID contractId;
    private UUID missionId;
    private Long companyId;
    private Long consultantId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal dailyRate;
}