package be.smc.education.profacile.consultingservice.core.entity;

import be.smc.education.profacile.consultingservice.core.entity.enums.ModerationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "consultant_ratings", indexes = {
        @Index(name = "idx_consultant_ratings_consultant_id", columnList = "consultant_id"),
        @Index(name = "idx_consultant_ratings_client_id", columnList = "client_id"),
        @Index(name = "idx_consultant_ratings_mission_id", columnList = "mission_id"),
        @Index(name = "idx_consultant_ratings_published", columnList = "is_published"),
        @Index(name = "idx_consultant_ratings_status", columnList = "moderation_status"),
        @Index(name = "idx_consultant_ratings_created", columnList = "created_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"mission"})
public class ConsultantRating {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    // ========== FOREIGN KEYS (NO JPA RELATIONS) ==========

    @NotNull
    @Column(name = "consultant_id", nullable = false)
    private UUID consultantId;

    @NotNull
    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mission_id", nullable = false)
    private Mission mission;

    // ========== RATINGS (1-5) ==========

    @NotNull
    @DecimalMin(value = "1.0")
    @DecimalMax(value = "5.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "overall_rating", nullable = false, precision = 3, scale = 2)
    private BigDecimal overallRating;

    @DecimalMin(value = "1.0")
    @DecimalMax(value = "5.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "communication_score", precision = 3, scale = 2)
    private BigDecimal communicationScore;

    @DecimalMin(value = "1.0")
    @DecimalMax(value = "5.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "professionalism_score", precision = 3, scale = 2)
    private BigDecimal professionalismScore;

    @DecimalMin(value = "1.0")
    @DecimalMax(value = "5.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "expertise_score", precision = 3, scale = 2)
    private BigDecimal expertiseScore;

    @DecimalMin(value = "1.0")
    @DecimalMax(value = "5.0")
    @Digits(integer = 1, fraction = 2)
    @Column(name = "timeliness_score", precision = 3, scale = 2)
    private BigDecimal timelinessScore;

    // ========== CONTENT ==========

    @Size(max = 200)
    @Column(name = "title", length = 200)
    private String title;

    @Size(min = 20, max = 2000)
    @Column(name = "detailed_comment", columnDefinition = "TEXT")
    private String detailedComment;

    @Size(max = 1000)
    @Column(name = "positive_aspects", columnDefinition = "TEXT")
    private String positiveAspects;

    @Size(max = 1000)
    @Column(name = "negative_aspects", columnDefinition = "TEXT")
    private String negativeAspects;

    // ========== RECOMMENDATIONS ==========

    @Column(name = "would_recommend")
    private Boolean wouldRecommend;

    @Column(name = "would_hire_again")
    private Boolean wouldHireAgain;

    // ========== MODERATION ==========

    @Enumerated(EnumType.STRING)
    @Column(name = "moderation_status", nullable = false, length = 20)
    @Builder.Default
    private ModerationStatus moderationStatus = ModerationStatus.PENDING;

    @Column(name = "is_published", nullable = false)
    @Builder.Default
    private Boolean isPublished = false;

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "moderated_by")
    private UUID moderatedBy;

    @Column(name = "moderated_at")
    private LocalDateTime moderatedAt;

    @Size(max = 500)
    @Column(name = "moderation_notes", length = 500)
    private String moderationNotes;

    // ========== RESPONSES ==========

    @Size(max = 1000)
    @Column(name = "consultant_response", columnDefinition = "TEXT")
    private String consultantResponse;

    @Column(name = "consultant_responded_at")
    private LocalDateTime consultantRespondedAt;

    @Size(max = 1000)
    @Column(name = "admin_response", columnDefinition = "TEXT")
    private String adminResponse;

    // ========== ENGAGEMENT ==========

    @Column(name = "helpful_votes", nullable = false)
    @Builder.Default
    private Integer helpfulVotes = 0;

    @Column(name = "total_votes", nullable = false)
    @Builder.Default
    private Integer totalVotes = 0;

    @Column(name = "reported_count", nullable = false)
    @Builder.Default
    private Integer reportedCount = 0;

    // ========== QUALITY METRICS ==========

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Digits(integer = 3, fraction = 2)
    @Column(name = "quality_score", precision = 5, scale = 2)
    private BigDecimal qualityScore;

    // ========== AUDIT ==========

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // ========== BUSINESS METHODS ==========

    public BigDecimal calculateWeightedAverage() {
        if (communicationScore == null || professionalismScore == null ||
                expertiseScore == null || timelinessScore == null) {
            return null;
        }

        BigDecimal sum = communicationScore
                .add(professionalismScore)
                .add(expertiseScore)
                .add(timelinessScore);

        return sum.divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateQualityScore() {
        BigDecimal score = BigDecimal.ZERO;

        if (overallRating != null) {
            score = score.add(overallRating.multiply(BigDecimal.valueOf(8)));
        }

        if (detailedComment != null) {
            int length = detailedComment.length();
            BigDecimal lengthScore = BigDecimal.valueOf(Math.min(length / 50.0, 20));
            score = score.add(lengthScore);
        }

        if (communicationScore != null && professionalismScore != null &&
                expertiseScore != null && timelinessScore != null) {
            score = score.add(BigDecimal.valueOf(20));
        }

        if (totalVotes > 0) {
            double helpfulRatio = (double) helpfulVotes / totalVotes;
            score = score.add(BigDecimal.valueOf(helpfulRatio * 20));
        }

        return score.min(BigDecimal.valueOf(100));
    }

    public void addConsultantResponse(String response) {
        this.consultantResponse = response;
        this.consultantRespondedAt = LocalDateTime.now();
    }

    public void moderate(UUID moderatorId, ModerationStatus status, String notes) {
        this.moderationStatus = status;
        this.moderatedBy = moderatorId;
        this.moderatedAt = LocalDateTime.now();
        this.moderationNotes = notes;

        if (status == ModerationStatus.APPROVED) {
            this.isPublished = true;
        } else if (status == ModerationStatus.REJECTED) {
            this.isPublished = false;
        }
    }

    public void publish() {
        this.isPublished = true;
        this.moderationStatus = ModerationStatus.APPROVED;
    }

    public void report() {
        this.reportedCount++;
        if (this.reportedCount >= 3) {
            this.moderationStatus = ModerationStatus.UNDER_REVIEW;
        }
    }
}