package be.smc.education.profacile.consultingservice.core.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing an invoice for consulting services
 */
@Entity
@Table(name = "invoices", indexes = {
        @Index(name = "idx_invoices_contract_id", columnList = "contract_id"),
        @Index(name = "idx_invoices_timesheet_id", columnList = "timesheet_id"),
        @Index(name = "idx_invoices_consultant_id", columnList = "consultant_id"),
        @Index(name = "idx_invoices_company_id", columnList = "company_id"),
        @Index(name = "idx_invoices_status", columnList = "status"),
        @Index(name = "idx_invoices_invoice_number", columnList = "invoice_number"),
        @Index(name = "idx_invoices_invoice_date", columnList = "invoice_date"),
        @Index(name = "idx_invoices_due_date", columnList = "due_date")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"lineItems", "metadata"})
public class Invoice {

    // ========== IDENTITY ==========

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Invoice number is required")
    @Size(max = 100, message = "Invoice number cannot exceed 100 characters")
    @Column(name = "invoice_number", nullable = false, unique = true, length = 100)
    private String invoiceNumber;

    // ========== RELATIONSHIPS ==========

    @NotNull(message = "Contract is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timesheet_id")
    private Timesheet timesheet;

    @NotNull(message = "Consultant ID is required")
    @Column(name = "consultant_id", nullable = false)
    private UUID consultantId;

    @Size(max = 255, message = "Consultant name cannot exceed 255 characters")
    @Column(name = "consultant_name", length = 255)
    private String consultantName;

    @NotNull(message = "Company ID is required")
    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Size(max = 255, message = "Company name cannot exceed 255 characters")
    @Column(name = "company_name", length = 255)
    private String companyName;

    // ========== DATES ==========

    @NotNull(message = "Invoice date is required")
    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @NotNull(message = "Due date is required")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "period_start")
    private LocalDate periodStart;

    @Column(name = "period_end")
    private LocalDate periodEnd;

    // ========== STATUS ==========

    @NotBlank(message = "Status is required")
    @Size(max = 50)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private String status = "DRAFT"; // DRAFT, SENT, PAID, OVERDUE, CANCELLED

    // ========== AMOUNTS ==========

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 3, fraction = 2)
    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal taxRate = new BigDecimal("21.00"); // 21% VAT Belgium

    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "paid_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @NotBlank
    @Size(max = 3)
    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "EUR";

    // ========== LINE ITEMS ==========

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InvoiceLineItem> lineItems = new ArrayList<>();

    // ========== BILLING DETAILS ==========

    @Size(max = 500, message = "Consultant address cannot exceed 500 characters")
    @Column(name = "consultant_address", columnDefinition = "TEXT")
    private String consultantAddress;

    @Size(max = 50, message = "Consultant VAT number cannot exceed 50 characters")
    @Column(name = "consultant_vat_number", length = 50)
    private String consultantVatNumber;

    @Size(max = 500, message = "Company address cannot exceed 500 characters")
    @Column(name = "company_address", columnDefinition = "TEXT")
    private String companyAddress;

    @Size(max = 50, message = "Company VAT number cannot exceed 50 characters")
    @Column(name = "company_vat_number", length = 50)
    private String companyVatNumber;

    // ========== PAYMENT ==========

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // ========== NOTES ==========

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Size(max = 1000, message = "Terms cannot exceed 1000 characters")
    @Column(name = "terms", columnDefinition = "TEXT")
    private String terms;

    // ========== DELIVERY ==========

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "sent_to_email", length = 255)
    private String sentToEmail;

    @Size(max = 1000, message = "PDF URL cannot exceed 1000 characters")
    @Column(name = "pdf_url", length = 1000)
    private String pdfUrl;

    // ========== METADATA ==========

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    // ========== AUDIT ==========

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    // ========== BUSINESS METHODS ==========

    /**
     * Add line item
     */
    public void addLineItem(InvoiceLineItem lineItem) {
        lineItems.add(lineItem);
        lineItem.setInvoice(this);
        recalculateTotals();
    }

    /**
     * Remove line item
     */
    public void removeLineItem(InvoiceLineItem lineItem) {
        lineItems.remove(lineItem);
        lineItem.setInvoice(null);
        recalculateTotals();
    }

    /**
     * Recalculate totals
     */
    public void recalculateTotals() {
        this.subtotal = lineItems.stream()
                .map(InvoiceLineItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.taxAmount = subtotal.multiply(taxRate).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        this.totalAmount = subtotal.add(taxAmount);
    }

    /**
     * Send invoice
     */
    public void send(String email) {
        if (!"DRAFT".equals(status)) {
            throw new IllegalStateException("Only draft invoices can be sent");
        }

        this.status = "SENT";
        this.sentAt = LocalDateTime.now();
        this.sentToEmail = email;
    }

    /**
     * Mark as paid
     */
    public void markAsPaid(BigDecimal amount, String paymentRef, String method) {
        this.status = "PAID";
        this.paidAmount = amount;
        this.paidAt = LocalDateTime.now();
        this.paymentReference = paymentRef;
        this.paymentMethod = method;
    }

    /**
     * Cancel invoice
     */
    public void cancel() {
        if ("PAID".equals(status)) {
            throw new IllegalStateException("Cannot cancel paid invoice");
        }
        this.status = "CANCELLED";
    }

    /**
     * Check if invoice is overdue
     */
    public boolean isOverdue() {
        return "SENT".equals(status) && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Get days overdue
     */
    public Integer getDaysOverdue() {
        if (!isOverdue()) return 0;

        return (int) java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    @PrePersist
    protected void onCreate() {
        if (invoiceNumber == null) {
            invoiceNumber = "INV-" + LocalDate.now().getYear() + "-" +
                    UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (isOverdue() && "SENT".equals(status)) {
            this.status = "OVERDUE";
        }
    }
}