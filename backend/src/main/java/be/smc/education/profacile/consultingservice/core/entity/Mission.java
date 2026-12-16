package be.smc.education.profacile.consultingservice.core.entity;


import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionType;
import be.smc.education.profacile.consultingservice.core.entity.enums.RateType;
import be.smc.education.profacile.consultingservice.core.entity.enums.WorkMode;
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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Entity representing a consulting mission posted by a company
 */
@Entity
@Table(name = "missions", indexes = {
        @Index(name = "idx_missions_company_id", columnList = "company_id"),
        @Index(name = "idx_missions_created_by", columnList = "created_by"),
        @Index(name = "idx_missions_status", columnList = "status"),
        @Index(name = "idx_missions_mission_type", columnList = "mission_type"),
        @Index(name = "idx_missions_work_mode", columnList = "work_mode"),
        @Index(name = "idx_missions_start_date", columnList = "start_date"),
        @Index(name = "idx_missions_created_at", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"requiredSkills", "preferredSkills", "metadata"})
public class Mission {

    // ========== IDENTITY ==========

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Mission title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotBlank(message = "Mission reference is required")
    @Size(max = 50, message = "Reference cannot exceed 50 characters")
    @Column(name = "reference", nullable = false, unique = true, length = 50)
    private String reference;

    // ========== COMPANY & CLIENT INFO ==========

    @NotNull(message = "Company ID is required")
    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Size(max = 255, message = "Company name cannot exceed 255 characters")
    @Column(name = "company_name", length = 255)
    private String companyName;

    @NotNull(message = "Created by user ID is required")
    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Size(max = 255, message = "Contact name cannot exceed 255 characters")
    @Column(name = "contact_name", length = 255)
    private String contactName;

    @Email
    @Size(max = 255, message = "Contact email cannot exceed 255 characters")
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Size(max = 20, message = "Contact phone cannot exceed 20 characters")
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    // ========== MISSION DETAILS ==========

    @NotBlank(message = "Mission description is required")
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Size(max = 2000, message = "Requirements cannot exceed 2000 characters")
    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Size(max = 2000, message = "Responsibilities cannot exceed 2000 characters")
    @Column(name = "responsibilities", columnDefinition = "TEXT")
    private String responsibilities;

    @Size(max = 1000, message = "Deliverables cannot exceed 1000 characters")
    @Column(name = "deliverables", columnDefinition = "TEXT")
    private String deliverables;

    // ========== MISSION TYPE & MODE ==========

    @NotNull(message = "Mission type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "mission_type", nullable = false, length = 50)
    private MissionType missionType;

    @NotNull(message = "Work mode is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false, length = 50)
    @Builder.Default
    private WorkMode workMode = WorkMode.HYBRID;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private MissionStatus status = MissionStatus.DRAFT;

    // ========== LOCATION ==========

    @Size(max = 255, message = "Location cannot exceed 255 characters")
    @Column(name = "location", length = 255)
    private String location;

    @Size(max = 100, message = "City cannot exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    @Size(max = 3, message = "Country code must be 2-3 characters")
    @Pattern(regexp = "^[A-Z]{2,3}$", message = "Invalid country code")
    @Column(name = "country_code", length = 3)
    @Builder.Default
    private String countryCode = "BE";

    @Column(name = "remote_allowed", nullable = false)
    @Builder.Default
    private Boolean remoteAllowed = false;

    // ========== DURATION & DATES ==========

    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "duration_months")
    private Integer durationMonths;

    @Column(name = "is_extendable", nullable = false)
    @Builder.Default
    private Boolean isExtendable = false;

    // ========== BUDGET & RATES ==========

    @NotNull(message = "Rate type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "rate_type", nullable = false, length = 50)
    private RateType rateType;

    @DecimalMin(value = "0.01", message = "Minimum rate must be positive")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "min_rate", precision = 10, scale = 2)
    private BigDecimal minRate;

    @DecimalMin(value = "0.01", message = "Maximum rate must be positive")
    @Digits(integer = 8, fraction = 2)
    @Column(name = "max_rate", precision = 10, scale = 2)
    private BigDecimal maxRate;

    @NotBlank
    @Size(max = 3)
    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "EUR";

    @Digits(integer = 10, fraction = 2)
    @Column(name = "total_budget", precision = 12, scale = 2)
    private BigDecimal totalBudget;

    // ========== SKILLS ==========

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "mission_required_skills",
            joinColumns = @JoinColumn(name = "mission_id")
    )
    @Column(name = "skill")
    @Builder.Default
    private Set<String> requiredSkills = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "mission_preferred_skills",
            joinColumns = @JoinColumn(name = "mission_id")
    )
    @Column(name = "skill")
    @Builder.Default
    private Set<String> preferredSkills = new HashSet<>();

    @Column(name = "min_years_experience")
    @Min(value = 0, message = "Minimum years of experience cannot be negative")
    private Integer minYearsExperience;

    // ========== STATISTICS ==========

    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "application_count", nullable = false)
    @Builder.Default
    private Integer applicationCount = 0;

    @Column(name = "shortlist_count", nullable = false)
    @Builder.Default
    private Integer shortlistCount = 0;

    @Column(name = "selected_consultant_id")
    private UUID selectedConsultantId;

    // ========== METADATA ==========

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    // ========== PUBLICATION ==========

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "max_applications")
    @Builder.Default
    private Integer maxApplications = 20;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    // ========== AUDIT ==========

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "updated_by")
    private UUID updatedBy;

    // ========== BUSINESS METHODS ==========

    /**
     * Publish the mission
     */
    public void publish() {
        if (status.canTransitionTo(MissionStatus.PUBLISHED)) {
            this.status = MissionStatus.PUBLISHED;
            this.publishedAt = LocalDateTime.now();
            if (this.expiresAt == null) {
                this.expiresAt = LocalDateTime.now().plusDays(60);
            }
        } else {
            throw new IllegalStateException("Cannot publish mission in status: " + status);
        }
    }

    /**
     * Move to review phase
     */
    public void startReview() {
        if (status.canTransitionTo(MissionStatus.IN_REVIEW)) {
            this.status = MissionStatus.IN_REVIEW;
        } else {
            throw new IllegalStateException("Cannot start review in status: " + status);
        }
    }

    /**
     * Select a consultant
     */
    public void selectConsultant(UUID consultantId) {
        if (status.canTransitionTo(MissionStatus.CONSULTANT_SELECTED)) {
            this.status = MissionStatus.CONSULTANT_SELECTED;
            this.selectedConsultantId = consultantId;
        } else {
            throw new IllegalStateException("Cannot select consultant in status: " + status);
        }
    }

    /**
     * Mark as active
     */
    public void activate() {
        if (status.canTransitionTo(MissionStatus.ACTIVE)) {
            this.status = MissionStatus.ACTIVE;
        } else {
            throw new IllegalStateException("Cannot activate mission in status: " + status);
        }
    }

    /**
     * Complete the mission
     */
    public void complete() {
        if (status.canTransitionTo(MissionStatus.COMPLETED)) {
            this.status = MissionStatus.COMPLETED;
        } else {
            throw new IllegalStateException("Cannot complete mission in status: " + status);
        }
    }

    /**
     * Cancel the mission
     */
    public void cancel() {
        if (status.canTransitionTo(MissionStatus.CANCELLED)) {
            this.status = MissionStatus.CANCELLED;
        } else {
            throw new IllegalStateException("Cannot cancel mission in status: " + status);
        }
    }

    /**
     * Mark as expired
     */
    public void markAsExpired() {
        if (status.canTransitionTo(MissionStatus.EXPIRED)) {
            this.status = MissionStatus.EXPIRED;
        }
    }

    /**
     * Increment view count
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    /**
     * Increment application count
     */
    public void incrementApplicationCount() {
        this.applicationCount++;
    }

    /**
     * Check if mission can receive applications
     */
    public boolean canReceiveApplications() {
        return status.canReceiveApplications() &&
                (maxApplications == null || applicationCount < maxApplications) &&
                (expiresAt == null || LocalDateTime.now().isBefore(expiresAt));
    }

    /**
     * Check if mission is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Calculate mission duration in days
     */
    public Integer getDurationInDays() {
        if (startDate != null && endDate != null) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        }
        return null;
    }

    @PrePersist
    protected void onCreate() {
        if (reference == null) {
            reference = "MISSION-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (isExpired() && status.canTransitionTo(MissionStatus.EXPIRED)) {
            markAsExpired();
        }
    }
}