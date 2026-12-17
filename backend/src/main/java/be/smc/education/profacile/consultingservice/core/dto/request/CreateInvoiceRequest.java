package be.smc.education.profacile.consultingservice.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvoiceRequest {
    
    @NotNull(message = "Contract ID is required")
    private UUID contractId;
    
    private UUID timesheetId;
    
    private LocalDate invoiceDate;
    
    private LocalDate dueDate;
    
    private LocalDate periodStart;
    
    private LocalDate periodEnd;
    
    private String notes;
    
    private String terms;
    
    private String consultantAddress;
    
    private String consultantVatNumber;
    
    private String companyAddress;
    
    private String companyVatNumber;
}

// ========================================

