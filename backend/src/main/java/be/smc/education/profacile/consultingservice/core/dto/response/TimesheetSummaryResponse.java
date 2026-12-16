package be.smc.education.profacile.consultingservice.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetSummaryResponse {

    private UUID consultantId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalHours;
    private BigDecimal totalDays;
    private BigDecimal billableHours;
    private BigDecimal nonBillableHours;
    private BigDecimal approvedHours;
    private BigDecimal pendingHours;
    private BigDecimal rejectedHours;
    private BigDecimal totalAmount;
    private BigDecimal approvedAmount;
    private BigDecimal pendingAmount;
    private Long timesheetCount;
}
