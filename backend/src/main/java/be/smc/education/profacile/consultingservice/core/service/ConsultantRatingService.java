package be.smc.education.profacile.consultingservice.core.service;

import be.smc.education.profacile.consultingservice.core.dto.records.*;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.enums.ModerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing consultant ratings and reviews.
 * Handles CRUD operations, moderation, statistics, and engagement.
 */
public interface ConsultantRatingService {

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    /**
     * Create a new rating for a consultant after mission completion.
     */
    ConsultantRating createRating(ConsultantRating rating, UUID clientId);

    /**
     * Update an existing rating (only before publication).
     */
    ConsultantRating updateRating(UUID ratingId, ConsultantRating updatedRating, UUID clientId);

    /**
     * Get rating by ID.
     */
    Optional<ConsultantRating> getRatingById(UUID ratingId);

    /**
     * Delete a rating.
     */
    void deleteRating(UUID ratingId, UUID clientId);

    // ========================================
    // SEARCH & RETRIEVAL
    // ========================================

    /**
     * Get all published ratings for a consultant.
     */
    Page<ConsultantRating> getPublishedRatingsForConsultant(UUID consultantId, Pageable pageable);

    /**
     * Get all ratings created by a client.
     */
    Page<ConsultantRating> getRatingsByClient(UUID clientId, Pageable pageable);

    /**
     * Get published ratings for a specific mission.
     */
    Page<ConsultantRating> getPublishedRatingsForMission(UUID missionId, Pageable pageable);

    /**
     * Get featured ratings (highlighted by admins).
     */
    Page<ConsultantRating> getFeaturedRatings(Pageable pageable);

    /**
     * Advanced search with filters.
     */
    Page<ConsultantRating> searchRatings(UUID consultantId, BigDecimal minRating,
                                         Boolean wouldRecommend, Pageable pageable);

    // ========================================
    // STATISTICS
    // ========================================

    /**
     * Get average rating for a consultant.
     */
    Optional<Double> getAverageRatingByConsultant(UUID consultantId);

    /**
     * Get comprehensive rating statistics (avg scores, total ratings).
     */
    ConsultantRatingStats getConsultantRatingStatistics(UUID consultantId);

    /**
     * Get rating distribution (5 stars, 4 stars, etc).
     */
    RatingDistribution getConsultantRatingDistribution(UUID consultantId);

    /**
     * Get top rated consultants with minimum rating count.
     */
    Page<TopRatedConsultant> getTopRatedConsultants(int minRatingCount, Pageable pageable);

    /**
     * Get overview of consultant ratings (stats + distribution + recommendation rate).
     */
    Map<String, Object> getConsultantRatingOverview(UUID consultantId);

    // ========================================
    // MODERATION
    // ========================================

    /**
     * Get ratings pending moderation.
     */
    Page<ConsultantRating> getPendingModerationRatings(Pageable pageable);

    /**
     * Get ratings by moderation status.
     */
    Page<ConsultantRating> getRatingsByModerationStatus(ModerationStatus status, Pageable pageable);

    /**
     * Moderate a rating (approve, reject, flag).
     */
    ConsultantRating moderateRating(UUID ratingId, UUID moderatorId, String status, String notes);

    /**
     * Flag a rating for review by moderator.
     */
    ConsultantRating flagRatingForReview(UUID ratingId, UUID moderatorId, String reason);

    /**
     * Report a rating as inappropriate (by users).
     */
    void reportRating(UUID ratingId, UUID reportedBy, String reason);

    // ========================================
    // ENGAGEMENT
    // ========================================

    /**
     * Vote a rating as helpful.
     */
    void voteHelpful(UUID ratingId, UUID userId);

    /**
     * Add consultant's response to a rating.
     */
    ConsultantRating addConsultantResponse(UUID ratingId, String response, UUID consultantId);

    /**
     * Update consultant's response.
     */
    ConsultantRating updateConsultantResponse(UUID ratingId, String response, UUID consultantId);

    /**
     * Delete consultant's response.
     */
    void deleteConsultantResponse(UUID ratingId, UUID consultantId);

    // ========================================
    // ADMIN OPERATIONS
    // ========================================

    /**
     * Feature/unfeature a rating.
     */
    ConsultantRating featureRating(UUID ratingId, boolean featured);

    /**
     * Mark rating as verified.
     */
    ConsultantRating verifyRating(UUID ratingId, UUID verifiedBy);

    // ========================================
    // VALIDATION
    // ========================================

    /**
     * Check if client can rate a mission (completed missions only).
     */
    boolean canClientRateMission(UUID clientId, UUID missionId);

    /**
     * Check if client has already rated a mission.
     */
    boolean hasClientRatedMission(UUID clientId, UUID missionId);

    ConsultantRating publishRating(UUID ratingId, UUID clientId);
}