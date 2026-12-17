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
 * Entity representing a consultant's timesheet for a contract
 */
@Entity
@Table(name = "timesheets", indexes = {
        @Index(name = "idx_timesheets_contract_id", columnList = "contract_id"),
        @Index(name = "idx_timesheets_consultant_id", columnList = "consultant_id"),
        @Index(name = "idx_timesheets_status", columnList = "status"),
        @Index(name = "idx_timesheets_period_start", columnList = "period_start"),
        @Index(name = "idx_timesheets_created_at", columnList = "created_at")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_contract_period", columnNames = {"contract_id", "period_start", "period_end"})
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"entries", "metadata"})
public class Timesheet {

    // ========== IDENTITY ==========

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Timesheet reference is required")
    @Size(max = 100, message = "Reference cannot exceed 100 characters")
    @Column(name = "reference", nullable = false, unique = true, length = 100)
    private String reference;

    // ========== RELATIONSHIPS ==========

    @NotNull(message = "Contract is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @NotNull(message = "Consultant ID is required")
    @Column(name = "consultant_id", nullable = false)
    private UUID consultantId;

    // ========== PERIOD ==========

    @NotNull(message = "Period start is required")
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @NotNull(message = "Period end is required")
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "month")
    private Integer month;

    @Column(name = "year")
    private Integer year;

    // ========== STATUS ==========

    @NotBlank(message = "Status is required")
    @Size(max = 50)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private String status = "DRAFT"; // DRAFT, SUBMITTED, APPROVED, REJECTED, PAID

    // ========== TIME TRACKING ==========

    @NotNull
    @DecimalMin(value = "0.0")
    @Digits(integer = 5, fraction = 2)
    @Column(name = "total_hours", nullable = false, precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal totalHours = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.0")
    @Digits(integer = 5, fraction = 2)
    @Column(name = "total_days", nullable = false, precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal totalDays = BigDecimal.ZERO;

    @DecimalMin(value = "0.0")
    @Digits(integer = 5, fraction = 2)
    @Column(name = "overtime_hours", precision = 7, scale = 2)
    @Builder.Default
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    // ========== ENTRIES ==========

    @OneToMany(mappedBy = "timesheet", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TimesheetEntry> entries = new ArrayList<>();

    // ========== APPROVAL ==========

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Size(max = 255, message = "Approver name cannot exceed 255 characters")
    @Column(name = "approver_name", length = 255)
    private String approverName;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "rejected_by")
    private UUID rejectedBy;

    @Size(max = 1000, message = "Rejection reason cannot exceed 1000 characters")
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    // ========== NOTES ==========

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Size(max = 1000, message = "Approval notes cannot exceed 1000 characters")
    @Column(name = "approval_notes", columnDefinition = "TEXT")
    private String approvalNotes;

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

    // ========== BUSINESS METHODS ==========

    /**
     * Add timesheet entry
     */
    public void addEntry(TimesheetEntry entry) {
        entries.add(entry);
        entry.setTimesheet(this);
        recalculateTotals();
    }

    /**
     * Remove timesheet entry
     */
    public void removeEntry(TimesheetEntry entry) {
        entries.remove(entry);
        entry.setTimesheet(null);
        recalculateTotals();
    }

    /**
     * Recalculate total hours and days
     */
    public void recalculateTotals() {
        this.totalHours = entries.stream()
                .map(TimesheetEntry::getHoursWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalDays = entries.stream()
                .map(TimesheetEntry::getDaysWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Submit for approval
     */
    public void submit() {
        if (!"DRAFT".equals(status)) {
            throw new IllegalStateException("Only draft timesheets can be submitted");
        }

        if (entries.isEmpty()) {
            throw new IllegalStateException("Cannot submit empty timesheet");
        }

        this.status = "SUBMITTED";
        this.submittedAt = LocalDateTime.now();
    }

    /**
     * Approve timesheet
     */
    public void approve(UUID approverId, String approverName, String notes) {
        if (!"SUBMITTED".equals(status)) {
            throw new IllegalStateException("Only submitted timesheets can be approved");
        }

        this.status = "APPROVED";
        this.approvedAt = LocalDateTime.now();
        this.approvedBy = approverId;
        this.approverName = approverName;
        this.approvalNotes = notes;
    }

    /**
     * Reject timesheet
     */
    public void reject(UUID rejectorId, String reason) {
        if (!"SUBMITTED".equals(status)) {
            throw new IllegalStateException("Only submitted timesheets can be rejected");
        }

        this.status = "REJECTED";
        this.rejectedAt = LocalDateTime.now();
        this.rejectedBy = rejectorId;
        this.rejectionReason = reason;
    }

    /**
     * Mark as paid
     */
    public void markAsPaid() {
        if (!"APPROVED".equals(status)) {
            throw new IllegalStateException("Only approved timesheets can be marked as paid");
        }

        this.status = "PAID";
    }

    /**
     * Check if timesheet can be edited
     */
    public boolean canBeEdited() {
        return "DRAFT".equals(status) || "REJECTED".equals(status);
    }

    @PrePersist
    protected void onCreate() {
        if (reference == null) {
            reference = "TS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (month == null && periodStart != null) {
            month = periodStart.getMonthValue();
        }
        if (year == null && periodStart != null) {
            year = periodStart.getYear();
        }
    }
}