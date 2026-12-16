package be.smc.education.profacile.consultingservice.core.entity;

import be.smc.education.profacile.consultingservice.core.entity.enums.ContractStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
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
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a consulting contract between company and consultant
 */
@Entity
@Table(name = "contracts", indexes = {
        @Index(name = "idx_contracts_mission_id", columnList = "mission_id"),
        @Index(name = "idx_contracts_consultant_id", columnList = "consultant_id"),
        @Index(name = "idx_contracts_company_id", columnList = "company_id"),
        @Index(name = "idx_contracts_status", columnList = "status"),
        @Index(name = "idx_contracts_start_date", columnList = "start_date"),
        @Index(name = "idx_contracts_end_date", columnList = "end_date"),
        @Index(name = "idx_contracts_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"terms", "metadata"})
public class Contract {

    // ========== IDENTITY ==========

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Contract reference is required")
    @Size(max = 100, message = "Reference cannot exceed 100 characters")
    @Column(name = "reference", nullable = false, unique = true, length = 100)
    private String reference;

    // ========== RELATIONSHIPS ==========

    @NotNull(message = "Mission is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id", nullable = false)
    private Mission mission;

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

    // ========== CONTRACT DETAILS ==========

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private ContractStatus status = ContractStatus.DRAFT;

    // ========== DURATION ==========

    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "original_end_date")
    private LocalDate originalEndDate;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "extension_count", nullable = false)
    @Builder.Default
    private Integer extensionCount = 0;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    // ========== FINANCIAL TERMS ==========

    @NotNull(message = "Rate type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "rate_type", nullable = false, length = 50)
    private RateType rateType;

    @NotNull(message = "Rate is required")
    @DecimalMin(value = "0.01", message = "Rate must be positive")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal rate;

    @Column(name = "daily_rate", precision = 10, scale = 2)
    private BigDecimal dailyRate;

    @NotBlank
    @Size(max = 3)
    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_contract_value", precision = 12, scale = 2)
    private BigDecimal totalContractValue;

    @Digits(integer = 10, fraction = 2)
    @Column(name = "invoiced_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    @Digits(integer = 10, fraction = 2)
    @Column(name = "paid_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "payment_terms_days")
    @Builder.Default
    private Integer paymentTermsDays = 30;

    // ========== WORK DETAILS ==========

    @Size(max = 50, message = "Work mode cannot exceed 50 characters")
    @Column(name = "work_mode", length = 50)
    private String workMode;

    @Size(max = 255, message = "Location cannot exceed 255 characters")
    @Column(name = "location", length = 255)
    private String location;

    // ========== TERMS & CONDITIONS ==========

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "terms", columnDefinition = "jsonb")
    private Map<String, Object> terms;

    @Size(max = 5000, message = "Terms and conditions cannot exceed 5000 characters")
    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;

    @Size(max = 5000, message = "Special conditions cannot exceed 5000 characters")
    @Column(name = "special_conditions", columnDefinition = "TEXT")
    private String specialConditions;

    @Size(max = 2000, message = "Deliverables cannot exceed 2000 characters")
    @Column(name = "deliverables", columnDefinition = "TEXT")
    private String deliverables;

    // ========== SIGNATURES ==========

    @Column(name = "company_signed_at")
    private LocalDateTime companySignedAt;

    @Column(name = "company_signed_by")
    private UUID companySignedBy;

    @Size(max = 255, message = "Company signatory name cannot exceed 255 characters")
    @Column(name = "company_signatory_name", length = 255)
    private String companySignatoryName;

    @Column(name = "consultant_signed_at")
    private LocalDateTime consultantSignedAt;

    @Column(name = "is_fully_signed", nullable = false)
    @Builder.Default
    private Boolean isFullySigned = false;

    // ========== PERFORMANCE ==========

    @Column(name = "total_days_worked")
    @Builder.Default
    private Integer totalDaysWorked = 0;

    @Column(name = "total_hours_worked")
    @Builder.Default
    private Integer totalHoursWorked = 0;

    @Column(name = "completion_percentage")
    @Builder.Default
    private Integer completionPercentage = 0;

    // ========== TERMINATION ==========

    @Column(name = "termination_reason", columnDefinition = "TEXT")
    private String terminationReason;

    @Column(name = "terminated_by")
    private UUID terminatedBy;

    @Column(name = "termination_notice_date")
    private LocalDate terminationNoticeDate;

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

    @Column(name = "updated_by")
    private UUID updatedBy;

    // ========== BUSINESS METHODS ==========

    /**
     * Calculate total contract value based on daily rate and duration
     */
    public void calculateTotalValue() {
        if (dailyRate != null && durationDays != null) {
            this.totalContractValue = dailyRate.multiply(BigDecimal.valueOf(durationDays));
        } else if (rate != null && durationDays != null) {
            this.totalContractValue = rate.multiply(BigDecimal.valueOf(durationDays));
        }
    }

    /**
     * Calculate duration in days between start and end date
     */
    public void calculateDuration() {
        if (startDate != null && endDate != null) {
            this.durationDays = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
    }

    /**
     * Sign by company
     */
    public void signByCompany(UUID userId) {
        this.companySignedAt = LocalDateTime.now();
        this.companySignedBy = userId;
        checkIfFullySigned();
    }

    /**
     * Sign by company with signatory name
     */
    public void signByCompany(UUID userId, String signatoryName) {
        this.companySignedAt = LocalDateTime.now();
        this.companySignedBy = userId;
        this.companySignatoryName = signatoryName;
        checkIfFullySigned();
    }

    /**
     * Sign by consultant
     */
    public void signByConsultant() {
        this.consultantSignedAt = LocalDateTime.now();
        checkIfFullySigned();
    }

    /**
     * Check if contract is fully signed
     */
    private void checkIfFullySigned() {
        if (companySignedAt != null && consultantSignedAt != null) {
            this.isFullySigned = true;
            if (this.status == ContractStatus.PENDING_SIGNATURE) {
                this.status = ContractStatus.ACTIVE;
            }
        }
    }

    /**
     * Activate the contract
     */
    public void activate() {
        if (isFullySigned && status == ContractStatus.PENDING_SIGNATURE) {
            this.status = ContractStatus.ACTIVE;
        } else {
            throw new IllegalStateException("Contract must be fully signed to activate");
        }
    }

    /**
     * Put contract on hold
     */
    public void putOnHold() {
        if (status == ContractStatus.ACTIVE) {
            this.status = ContractStatus.ON_HOLD;
        } else {
            throw new IllegalStateException("Only active contracts can be put on hold");
        }
    }

    /**
     * Resume from hold
     */
    public void resume() {
        if (status == ContractStatus.ON_HOLD) {
            this.status = ContractStatus.ACTIVE;
        } else {
            throw new IllegalStateException("Only on-hold contracts can be resumed");
        }
    }

    /**
     * Extend the contract
     */
    public void extend(LocalDate newEndDate) {
        if (status != ContractStatus.ACTIVE) {
            throw new IllegalStateException("Only active contracts can be extended");
        }

        if (newEndDate.isBefore(this.endDate)) {
            throw new IllegalArgumentException("New end date must be after current end date");
        }

        if (this.originalEndDate == null) {
            this.originalEndDate = this.endDate;
        }

        this.endDate = newEndDate;
        this.extensionCount++;
    }

    /**
     * Complete the contract
     */
    public void complete() {
        if (status == ContractStatus.ACTIVE || status == ContractStatus.ON_HOLD) {
            this.status = ContractStatus.COMPLETED;
            this.completionPercentage = 100;
        } else {
            throw new IllegalStateException("Cannot complete contract in status: " + status);
        }
    }

    /**
     * Terminate the contract
     */
    public void terminate(UUID userId, String reason) {
        if (!status.isFinal()) {
            this.status = ContractStatus.TERMINATED;
            this.terminatedBy = userId;
            this.terminationReason = reason;
        } else {
            throw new IllegalStateException("Cannot terminate contract in final status: " + status);
        }
    }

    /**
     * Update work statistics
     */
    public void updateWorkStatistics(int daysWorked, int hoursWorked) {
        this.totalDaysWorked += daysWorked;
        this.totalHoursWorked += hoursWorked;
        updateCompletionPercentage();
    }

    /**
     * Update completion percentage
     */
    private void updateCompletionPercentage() {
        if (startDate != null && endDate != null) {
            long totalDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
            long daysPassed = java.time.temporal.ChronoUnit.DAYS.between(startDate, LocalDate.now());

            if (totalDays > 0) {
                this.completionPercentage = Math.min(100, (int) ((daysPassed * 100) / totalDays));
            }
        }
    }

    /**
     * Check if contract is active
     */
    public boolean isActive() {
        return status == ContractStatus.ACTIVE &&
                LocalDate.now().isAfter(startDate) &&
                LocalDate.now().isBefore(endDate);
    }

    /**
     * Check if contract is expiring soon
     */
    public boolean isExpiringSoon(int daysThreshold) {
        if (endDate == null) return false;

        LocalDate thresholdDate = LocalDate.now().plusDays(daysThreshold);
        return endDate.isBefore(thresholdDate) && !status.isFinal();
    }

    /**
     * Calculate remaining days
     */
    public Integer getRemainingDays() {
        if (endDate == null || status.isFinal()) return 0;

        long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
        return Math.max(0, (int) days);
    }

    /**
     * Calculate total contract days
     */
    public Integer getTotalContractDays() {
        if (startDate == null || endDate == null) return null;

        return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }

    @PrePersist
    protected void onCreate() {
        if (reference == null) {
            reference = "CONTRACT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (originalEndDate == null && endDate != null) {
            originalEndDate = endDate;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateCompletionPercentage();

        // Auto-expire if end date passed
        if (status == ContractStatus.ACTIVE &&
                endDate != null &&
                LocalDate.now().isAfter(endDate)) {
            this.status = ContractStatus.EXPIRED;
        }
    }
}