package be.smc.education.profacile.consultingservice.core.dto.response;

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
public class InvoiceResponse {

    private UUID id;

    private String invoiceNumber;

    private UUID contractId;

    private UUID timesheetId;

    private UUID consultantId;

    private String consultantName;

    private UUID companyId;

    private String companyName;

    private LocalDate invoiceDate;

    private LocalDate dueDate;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private String status;

    private BigDecimal subtotal;

    private BigDecimal taxAmount;

    private BigDecimal taxRate;

    private BigDecimal totalAmount;

    private BigDecimal paidAmount;

    private String currency;

    private Integer lineItemCount;

    private String consultantAddress;

    private String consultantVatNumber;

    private String companyAddress;

    private String companyVatNumber;

    private String paymentMethod;

    private String paymentReference;

    private LocalDateTime paidAt;

    private String notes;

    private String terms;

    private LocalDateTime sentAt;

    private String sentToEmail;

    private String pdfUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Boolean isOverdue;

    private Integer daysOverdue;
}
