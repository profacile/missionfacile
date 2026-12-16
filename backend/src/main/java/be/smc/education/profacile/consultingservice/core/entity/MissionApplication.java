package be.smc.education.profacile.consultingservice.core.entity;


import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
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
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Entity representing a consultant's application to a mission
 */
@Entity
@Table(name = "mission_applications", indexes = {
        @Index(name = "idx_applications_mission_id", columnList = "mission_id"),
        @Index(name = "idx_applications_consultant_id", columnList = "consultant_id"),
        @Index(name = "idx_applications_status", columnList = "status"),
        @Index(name = "idx_applications_created_at", columnList = "created_at")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_mission_consultant", columnNames = {"mission_id", "consultant_id"})
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"metadata"})
public class MissionApplication {

    // ========== IDENTITY ==========

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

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

    @Email
    @Size(max = 255, message = "Consultant email cannot exceed 255 characters")
    @Column(name = "consultant_email", length = 255)
    private String consultantEmail;

    // ========== APPLICATION DETAILS ==========

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private MissionApplicationStatus status = MissionApplicationStatus.SUBMITTED;

    @NotBlank(message = "Cover message is required")
    @Size(max = 2000, message = "Cover message cannot exceed 2000 characters")
    @Column(name = "cover_message", nullable = false, columnDefinition = "TEXT")
    private String coverMessage;

    @Size(max = 1000, message = "Motivation cannot exceed 1000 characters")
    @Column(name = "motivation", columnDefinition = "TEXT")
    private String motivation;

    @Size(max = 1000, message = "Relevant experience cannot exceed 1000 characters")
    @Column(name = "relevant_experience", columnDefinition = "TEXT")
    private String relevantExperience;

    // ========== PROPOSED RATE ==========

    @NotNull(message = "Rate type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "rate_type", nullable = false, length = 50)
    private RateType rateType;

    @NotNull(message = "Proposed rate is required")
    @DecimalMin(value = "0.01", message = "Proposed rate must be positive")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "proposed_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal proposedRate;

    @NotBlank
    @Size(max = 3)
    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "EUR";

    // ========== AVAILABILITY ==========

    @Column(name = "available_from")
    private LocalDateTime availableFrom;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    // ========== ATTACHMENTS ==========

    @Size(max = 1000, message = "CV URL cannot exceed 1000 characters")
    @Column(name = "cv_url", length = 1000)
    private String cvUrl;

    @Size(max = 1000, message = "Portfolio URL cannot exceed 1000 characters")
    @Column(name = "portfolio_url", length = 1000)
    private String portfolioUrl;

    // ========== REVIEW ==========

    @Column(name = "reviewed_by")
    private UUID reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Size(max = 1000, message = "Review notes cannot exceed 1000 characters")
    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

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

    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;

    // ========== BUSINESS METHODS ==========

    /**
     * Move to under review
     */
    public void startReview() {
        if (status == MissionApplicationStatus.SUBMITTED) {
            this.status = MissionApplicationStatus.UNDER_REVIEW;
        } else {
            throw new IllegalStateException("Can only review submitted applications");
        }
    }

    /**
     * Add to shortlist
     */
    public void shortlist() {
        if (status == MissionApplicationStatus.UNDER_REVIEW || status == MissionApplicationStatus.SUBMITTED) {
            this.status = MissionApplicationStatus.SHORTLISTED;
        } else {
            throw new IllegalStateException("Cannot shortlist application in status: " + status);
        }
    }

    /**
     * Schedule interview
     */
    public void scheduleInterview() {
        if (status == MissionApplicationStatus.SHORTLISTED || status == MissionApplicationStatus.UNDER_REVIEW) {
            this.status = MissionApplicationStatus.INTERVIEW_SCHEDULED;
        } else {
            throw new IllegalStateException("Cannot schedule interview in status: " + status);
        }
    }

    /**
     * Accept application
     */
    public void accept(UUID reviewerId) {
        if (!status.isFinal()) {
            this.status = MissionApplicationStatus.ACCEPTED;
            this.reviewedBy = reviewerId;
            this.reviewedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot accept application in final status: " + status);
        }
    }

    /**
     * Reject application
     */
    public void reject(UUID reviewerId, String reason) {
        if (!status.isFinal()) {
            this.status = MissionApplicationStatus.REJECTED;
            this.reviewedBy = reviewerId;
            this.reviewedAt = LocalDateTime.now();
            this.rejectionReason = reason;
        } else {
            throw new IllegalStateException("Cannot reject application in final status: " + status);
        }
    }

    /**
     * Withdraw application
     */
    public void withdraw() {
        if (!status.isFinal()) {
            this.status = MissionApplicationStatus.WITHDRAWN;
            this.withdrawnAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot withdraw application in final status: " + status);
        }
    }

    /**
     * Check if application is pending
     */
    public boolean isPending() {
        return status.isPending();
    }

    /**
     * Check if application is final
     */
    public boolean isFinal() {
        return status.isFinal();
    }
}