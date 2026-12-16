package be.smc.education.profacile.consultingservice.core.dto.response;

import be.smc.education.profacile.consultingservice.core.entity.enums.TimesheetStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetResponse {

    private UUID id;
    private UUID contractId;
    private UUID consultantId;
    private UUID companyId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private TimesheetStatus status;
    private BigDecimal totalHours;
    private BigDecimal billableHours;
    private BigDecimal totalAmount;
    private String notes;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private UUID approvedBy;
    private LocalDateTime rejectedAt;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
