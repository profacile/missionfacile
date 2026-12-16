package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;


public record TimesheetSummary(
            UUID consultantId,
            LocalDate periodStart,
            LocalDate periodEnd,
            BigDecimal totalHours,
            BigDecimal totalDays,
            BigDecimal billableHours,
            BigDecimal nonBillableHours,
            BigDecimal approvedHours,
            BigDecimal pendingHours,
            BigDecimal rejectedHours,
            BigDecimal totalAmount,
            BigDecimal approvedAmount,
            BigDecimal pendingAmount,
            Long timesheetCount
    ) {}