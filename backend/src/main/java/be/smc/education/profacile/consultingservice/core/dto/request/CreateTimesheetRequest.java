package be.smc.education.profacile.consultingservice.core.dto.request;

import jakarta.validation.constraints.*;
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
public class CreateTimesheetRequest {
    
    @NotNull(message = "Contract ID is required")
    private UUID contractId;
    
    @NotNull(message = "Period start is required")
    private LocalDate periodStart;
    
    @NotNull(message = "Period end is required")
    private LocalDate periodEnd;
    
    @NotNull(message = "Total hours is required")
    @Positive
    private BigDecimal totalHours;
    
    private BigDecimal billableHours;
    private String notes;
}
