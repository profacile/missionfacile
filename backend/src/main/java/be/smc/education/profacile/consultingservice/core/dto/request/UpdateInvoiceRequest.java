package be.smc.education.profacile.consultingservice.core.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInvoiceRequest {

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
