package be.smc.education.profacile.consultingservice.core.repository;

import be.smc.education.profacile.consultingservice.core.dto.records.*;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.enums.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for consultant ratings.
 * Handles database operations for ratings, statistics, and moderation.
 */
@Repository
public interface ConsultantRatingRepository extends JpaRepository<ConsultantRating, UUID> {

    // ========================================
    // BASIC QUERIES
    // ========================================

    /**
     * Find published ratings by consultant ID.
     */
    Page<ConsultantRating> findByConsultantIdAndIsPublishedTrue(UUID consultantId, Pageable pageable);

    /**
     * Find all ratings by client ID.
     */
    Page<ConsultantRating> findByClientId(UUID clientId, Pageable pageable);

    /**
     * Find published ratings by mission ID.
     */
    @Query("""
        SELECT r FROM ConsultantRating r
        WHERE r.mission.id = :missionId
        AND r.isPublished = true
    """)
    Page<ConsultantRating> findByMissionIdAndIsPublishedTrue(@Param("missionId") UUID missionId, Pageable pageable);

    /**
     * Find featured and published ratings.
     */
    @Query("""
        SELECT r FROM ConsultantRating r
        WHERE r.isFeatured = true
        AND r.isPublished = true
        ORDER BY r.createdAt DESC
    """)
    Page<ConsultantRating> findByIsFeaturedTrueAndIsPublishedTrue(Pageable pageable);

    /**
     * Check if client already rated a mission.
     */
    boolean existsByClientIdAndMissionId(UUID clientId, UUID missionId);

    /**
     * Find ratings by moderation status.
     */
    Page<ConsultantRating> findByModerationStatus(ModerationStatus status, Pageable pageable);

    /**
     * Find ratings with high report count.
     */
    Page<ConsultantRating> findByReportedCountGreaterThanEqual(int count, Pageable pageable);

    /**
     * Count published ratings for consultant.
     */
    Long countByConsultantIdAndIsPublishedTrue(UUID consultantId);

    /**
     * Count recommended ratings for consultant.
     */
    Long countByConsultantIdAndWouldRecommendTrueAndIsPublishedTrue(UUID consultantId);

    // ========================================
    // ADVANCED SEARCH
    // ========================================

    /**
     * Search ratings with filters.
     */
    @Query("""
        SELECT r FROM ConsultantRating r
        WHERE r.isPublished = true
        AND (:consultantId IS NULL OR r.consultantId = :consultantId)
        AND (:minRating IS NULL OR r.overallRating >= :minRating)
        AND (:wouldRecommend IS NULL OR r.wouldRecommend = :wouldRecommend)
        ORDER BY r.createdAt DESC
    """)
    Page<ConsultantRating> searchRatings(
            @Param("consultantId") UUID consultantId,
            @Param("minRating") BigDecimal minRating,
            @Param("wouldRecommend") Boolean wouldRecommend,
            Pageable pageable
    );

    /**
     * Search by keyword in title or comment.
     */
    @Query("""
        SELECT r FROM ConsultantRating r
        WHERE r.isPublished = true
        AND (LOWER(r.detailedComment) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<ConsultantRating> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find ratings in rating range.
     */
    @Query("""
        SELECT r FROM ConsultantRating r
        WHERE r.isPublished = true
        AND r.overallRating BETWEEN :minRating AND :maxRating
    """)
    Page<ConsultantRating> findByRatingRange(
            @Param("minRating") BigDecimal minRating,
            @Param("maxRating") BigDecimal maxRating,
            Pageable pageable
    );

    // ========================================
    // STATISTICS
    // ========================================

    /**
     * Get average rating for consultant.
     */
    @Query("""
        SELECT AVG(r.overallRating)
        FROM ConsultantRating r
        WHERE r.consultantId = :consultantId
        AND r.isPublished = true
    """)
    Optional<Double> getAverageRatingByConsultant(@Param("consultantId") UUID consultantId);

    /**
     * Get comprehensive rating statistics for consultant.
     */
    @Query("""
        SELECT new be.smc.education.profacile.consultingservice.core.dto.records.ConsultantRatingStats(
            COUNT(r),
            AVG(r.overallRating),
            AVG(r.communicationScore),
            AVG(r.professionalismScore),
            AVG(r.expertiseScore),
            AVG(r.timelinessScore)
        )
        FROM ConsultantRating r
        WHERE r.consultantId = :consultantId
        AND r.isPublished = true
    """)
    Optional<ConsultantRatingStats> getConsultantRatingStats(@Param("consultantId") UUID consultantId);

    /**
     * Get rating distribution (5 stars, 4 stars, etc).
     */
    @Query("""
        SELECT new be.smc.education.profacile.consultingservice.core.dto.records.RatingDistribution(
            COUNT(CASE WHEN r.overallRating >= 4.5 THEN 1 END),
            COUNT(CASE WHEN r.overallRating >= 3.5 AND r.overallRating < 4.5 THEN 1 END),
            COUNT(CASE WHEN r.overallRating >= 2.5 AND r.overallRating < 3.5 THEN 1 END),
            COUNT(CASE WHEN r.overallRating >= 1.5 AND r.overallRating < 2.5 THEN 1 END),
            COUNT(CASE WHEN r.overallRating < 1.5 THEN 1 END)
        )
        FROM ConsultantRating r
        WHERE r.consultantId = :consultantId
        AND r.isPublished = true
    """)
    Optional<RatingDistribution> getRatingDistribution(@Param("consultantId") UUID consultantId);

    /**
     * Get top rated consultants.
     */
    @Query("""
        SELECT new be.smc.education.profacile.consultingservice.core.dto.records.TopRatedConsultant(
            r.consultantId,
            COUNT(r),
            AVG(r.overallRating),
            SUM(r.helpfulVotes)
        )
        FROM ConsultantRating r
        WHERE r.isPublished = true
        GROUP BY r.consultantId
        HAVING COUNT(r) >= :minRatingCount
        ORDER BY AVG(r.overallRating) DESC, COUNT(r) DESC
    """)
    Page<TopRatedConsultant> getTopRatedConsultants(
            @Param("minRatingCount") int minRatingCount,
            Pageable pageable
    );

    // ========================================
    // TRENDS
    // ========================================

    /**
     * Get rating trend over time.
     */
    @Query("""
        SELECT new be.smc.education.profacile.consultingservice.core.dto.records.RatingTrendData(
            CAST(r.createdAt AS LocalDate),
            AVG(r.overallRating),
            COUNT(r)
        )
        FROM ConsultantRating r
        WHERE r.consultantId = :consultantId
        AND r.isPublished = true
        AND r.createdAt BETWEEN :start AND :end
        GROUP BY CAST(r.createdAt AS LocalDate)
        ORDER BY CAST(r.createdAt AS LocalDate)
    """)
    List<RatingTrendData> getRatingTrend(
            @Param("consultantId") UUID consultantId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // ========================================
    // SENTIMENT ANALYSIS
    // ========================================

    /**
     * Get sentiment analysis.
     */
    @Query("""
        SELECT new be.smc.education.profacile.consultingservice.core.dto.records.SentimentAnalysis(
            COUNT(CASE WHEN r.wouldRecommend = true THEN 1 END),
            COUNT(CASE WHEN r.wouldHireAgain = true THEN 1 END),
            COUNT(r)
        )
        FROM ConsultantRating r
        WHERE r.consultantId = :consultantId
        AND r.isPublished = true
    """)
    Optional<SentimentAnalysis> getSentimentAnalysis(@Param("consultantId") UUID consultantId);

    // ========================================
    // ENGAGEMENT (VOTES)
    // ========================================

    /**
     * Add helpful vote to rating.
     */
    @Modifying
    @Query("UPDATE ConsultantRating r SET r.helpfulVotes = r.helpfulVotes + 1, r.totalVotes = r.totalVotes + 1 WHERE r.id = :ratingId")
    void addHelpfulVote(@Param("ratingId") UUID ratingId);

    /**
     * Add vote (not helpful).
     */
    @Modifying
    @Query("UPDATE ConsultantRating r SET r.totalVotes = r.totalVotes + 1 WHERE r.id = :ratingId")
    void addVote(@Param("ratingId") UUID ratingId);

    /**
     * Update featured status.
     */
    @Modifying
    @Query("UPDATE ConsultantRating r SET r.isFeatured = :featured WHERE r.id = :ratingId")
    void updateFeaturedStatus(@Param("ratingId") UUID ratingId, @Param("featured") boolean featured);

    // ========================================
    // CLEANUP
    // ========================================

    /**
     * Delete old unpublished ratings.
     */
    @Modifying
    @Query("DELETE FROM ConsultantRating r WHERE r.isPublished = false AND r.createdAt < :cutoffDate")
    int deleteOldUnpublishedRatings(@Param("cutoffDate") LocalDateTime cutoffDate);

    // ========================================
    // VALIDATION
    // ========================================

    /**
     * Check if client can rate mission (mission completed and owned by client's company).
     */
    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM Mission m
        WHERE m.id = :missionId
        AND m.status = 'COMPLETED'
    """)
    boolean canClientRate(@Param("clientId") UUID clientId, @Param("missionId") UUID missionId);
}