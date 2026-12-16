package be.smc.education.profacile.consultingservice.core.service.impl;

import be.smc.education.profacile.consultingservice.core.dto.records.*;
import be.smc.education.profacile.consultingservice.core.entity.ConsultantRating;
import be.smc.education.profacile.consultingservice.core.entity.Mission;
import be.smc.education.profacile.consultingservice.core.entity.enums.MissionStatus;
import be.smc.education.profacile.consultingservice.core.entity.enums.ModerationStatus;
import be.smc.education.profacile.consultingservice.core.exception.RatingAccessException;
import be.smc.education.profacile.consultingservice.core.exception.RatingNotFoundException;
import be.smc.education.profacile.consultingservice.core.exception.RatingValidationException;
import be.smc.education.profacile.consultingservice.core.repository.ConsultantRatingRepository;
import be.smc.education.profacile.consultingservice.core.repository.MissionRepository;
import be.smc.education.profacile.consultingservice.core.service.ConsultantRatingService;
import be.smc.education.profacile.consultingservice.core.service.client.NotificationService;
import be.smc.education.profacile.consultingservice.core.service.client.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementation of consultant rating service.
 * Manages ratings, moderation, statistics and engagement.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConsultantRatingServiceImpl implements ConsultantRatingService {

    private final ConsultantRatingRepository ratingRepository;
    private final MissionRepository missionRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    private static final int MAX_RATINGS_PER_DAY = 3;
    private static final BigDecimal MIN_QUALITY_SCORE = BigDecimal.valueOf(50);

    // ========================================
    // CRUD OPERATIONS
    // ========================================

    @Override
    public ConsultantRating createRating(ConsultantRating rating, UUID clientId) {
        log.info("Creating rating for client: {} on mission: {}", clientId, rating.getMission().getId());

        // Validate mission
        Mission mission = validateMissionForRating(rating.getMission().getId(), clientId);

        // Check if client already rated this mission
        if (hasClientRatedMission(clientId, mission.getId())) {
            throw new RatingValidationException("Client has already rated this mission");
        }

        // Get consultant ID from mission
        UUID consultantId = mission.getSelectedConsultantId();
        if (consultantId == null) {
            throw new RatingValidationException("Mission has no assigned consultant");
        }

        // Set rating properties
        rating.setConsultantId(consultantId);
        rating.setClientId(clientId);
        rating.setMission(mission);
        rating.setModerationStatus(ModerationStatus.PENDING);
        rating.setIsPublished(false);
        rating.setIsVerified(false);
        rating.setIsFeatured(false);
        rating.setHelpfulVotes(0);
        rating.setTotalVotes(0);
        rating.setReportedCount(0);

        // Calculate overall rating if not provided
        if (rating.getOverallRating() == null) {
            BigDecimal weightedAverage = rating.calculateWeightedAverage();
            if (weightedAverage != null) {
                rating.setOverallRating(weightedAverage);
            }
        }

        // Validate content
        validateRatingContent(rating);

        // Save rating
        ConsultantRating savedRating = ratingRepository.save(rating);

        // Calculate and update quality score
        BigDecimal qualityScore = savedRating.calculateQualityScore();
        savedRating.setQualityScore(qualityScore);
        savedRating = ratingRepository.save(savedRating);

        // Auto-approve high quality ratings
        if (qualityScore.compareTo(MIN_QUALITY_SCORE) >= 0 && !containsSuspiciousContent(savedRating)) {
            savedRating.setModerationStatus(ModerationStatus.APPROVED);
            savedRating.setIsPublished(true);
            savedRating = ratingRepository.save(savedRating);
        }

        // Update consultant statistics
        updateConsultantAverages(consultantId);

        // Send notification
        notificationService.notifyConsultantRated(savedRating);

        log.info("Rating created with ID: {}", savedRating.getId());
        return savedRating;
    }

    @Override
    public ConsultantRating updateRating(UUID ratingId, ConsultantRating updatedRating, UUID clientId) {
        log.info("Updating rating: {} by client: {}", ratingId, clientId);

        // Find existing rating
        ConsultantRating existingRating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        // Check authorization
        if (!existingRating.getClientId().equals(clientId)) {
            throw new RatingAccessException("Client not authorized to update this rating");
        }

        // Prevent modification of published ratings
        if (existingRating.getIsPublished()) {
            throw new RatingValidationException("Published ratings cannot be modified");
        }

        // Update fields (null-safe)
        if (updatedRating.getTitle() != null) {
            existingRating.setTitle(updatedRating.getTitle());
        }
        if (updatedRating.getOverallRating() != null) {
            existingRating.setOverallRating(updatedRating.getOverallRating());
        }
        if (updatedRating.getCommunicationScore() != null) {
            existingRating.setCommunicationScore(updatedRating.getCommunicationScore());
        }
        if (updatedRating.getProfessionalismScore() != null) {
            existingRating.setProfessionalismScore(updatedRating.getProfessionalismScore());
        }
        if (updatedRating.getExpertiseScore() != null) {
            existingRating.setExpertiseScore(updatedRating.getExpertiseScore());
        }
        if (updatedRating.getTimelinessScore() != null) {
            existingRating.setTimelinessScore(updatedRating.getTimelinessScore());
        }
        if (updatedRating.getDetailedComment() != null) {
            existingRating.setDetailedComment(updatedRating.getDetailedComment());
        }
        if (updatedRating.getPositiveAspects() != null) {
            existingRating.setPositiveAspects(updatedRating.getPositiveAspects());
        }
        if (updatedRating.getNegativeAspects() != null) {
            existingRating.setNegativeAspects(updatedRating.getNegativeAspects());
        }
        if (updatedRating.getWouldRecommend() != null) {
            existingRating.setWouldRecommend(updatedRating.getWouldRecommend());
        }
        if (updatedRating.getWouldHireAgain() != null) {
            existingRating.setWouldHireAgain(updatedRating.getWouldHireAgain());
        }

        // Recalculate overall rating if needed
        if (existingRating.getOverallRating() == null) {
            BigDecimal weightedAverage = existingRating.calculateWeightedAverage();
            if (weightedAverage != null) {
                existingRating.setOverallRating(weightedAverage);
            }
        }

        // Validate updated content
        validateRatingContent(existingRating);

        // Save and recalculate quality score
        ConsultantRating savedRating = ratingRepository.save(existingRating);

        BigDecimal newQualityScore = savedRating.calculateQualityScore();
        savedRating.setQualityScore(newQualityScore);
        savedRating = ratingRepository.save(savedRating);

        // Update consultant statistics
        updateConsultantAverages(existingRating.getConsultantId());

        log.info("Rating updated: {}", ratingId);
        return savedRating;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConsultantRating> getRatingById(UUID ratingId) {
        return ratingRepository.findById(ratingId);
    }

    @Override
    public void deleteRating(UUID ratingId, UUID clientId) {
        log.info("Deleting rating: {} by client: {}", ratingId, clientId);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        // Check authorization
        if (!rating.getClientId().equals(clientId)) {
            throw new RatingAccessException("Client not authorized to delete this rating");
        }

        UUID consultantId = rating.getConsultantId();
        ratingRepository.delete(rating);

        // Update consultant statistics
        updateConsultantAverages(consultantId);

        log.info("Rating deleted: {}", ratingId);
    }

    // ========================================
    // SEARCH OPERATIONS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getPublishedRatingsForConsultant(UUID consultantId, Pageable pageable) {
        return ratingRepository.findByConsultantIdAndIsPublishedTrue(consultantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getRatingsByClient(UUID clientId, Pageable pageable) {
        return ratingRepository.findByClientId(clientId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getPublishedRatingsForMission(UUID missionId, Pageable pageable) {
        return ratingRepository.findByMissionIdAndIsPublishedTrue(missionId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getFeaturedRatings(Pageable pageable) {
        return ratingRepository.findByIsFeaturedTrueAndIsPublishedTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> searchRatings(UUID consultantId, BigDecimal minRating,
                                                Boolean wouldRecommend, Pageable pageable) {
        return ratingRepository.searchRatings(consultantId, minRating, wouldRecommend, pageable);
    }

    // ========================================
    // STATISTICS
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Optional<Double> getAverageRatingByConsultant(UUID consultantId) {
        return ratingRepository.getAverageRatingByConsultant(consultantId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "consultant-rating-stats", key = "#consultantId")
    public ConsultantRatingStats getConsultantRatingStatistics(UUID consultantId) {
        return ratingRepository.getConsultantRatingStats(consultantId)
                .orElse(new ConsultantRatingStats(0L, 0.0, 0.0, 0.0, 0.0, 0.0));
    }

    @Override
    @Transactional(readOnly = true)
    public RatingDistribution getConsultantRatingDistribution(UUID consultantId) {
        return ratingRepository.getRatingDistribution(consultantId)
                .orElse(new RatingDistribution(0L, 0L, 0L, 0L, 0L));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TopRatedConsultant> getTopRatedConsultants(int minRatingCount, Pageable pageable) {
        return ratingRepository.getTopRatedConsultants(minRatingCount, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getConsultantRatingOverview(UUID consultantId) {
        Map<String, Object> overview = new HashMap<>();

        ConsultantRatingStats stats = getConsultantRatingStatistics(consultantId);
        RatingDistribution distribution = getConsultantRatingDistribution(consultantId);

        overview.put("stats", stats);
        overview.put("distribution", distribution);
        overview.put("totalRatings", stats.totalRatings());
        overview.put("averageRating", stats.averageRating());
        overview.put("recommendationRate", calculateRecommendationRate(consultantId));

        return overview;
    }

    // ========================================
    // MODERATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getPendingModerationRatings(Pageable pageable) {
        return ratingRepository.findByModerationStatus(ModerationStatus.PENDING, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultantRating> getRatingsByModerationStatus(ModerationStatus status, Pageable pageable) {
        return ratingRepository.findByModerationStatus(status, pageable);
    }

    @Override
    public ConsultantRating moderateRating(UUID ratingId, UUID moderatorId, String status, String notes) {
        log.info("Moderating rating: {} by moderator: {} with status: {}", ratingId, moderatorId, status);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        ModerationStatus moderationStatus = ModerationStatus.valueOf(status.toUpperCase());
        rating.moderate(moderatorId, moderationStatus, notes);

        ConsultantRating savedRating = ratingRepository.save(rating);

        // Update consultant statistics if approved/rejected
        if (moderationStatus == ModerationStatus.APPROVED || moderationStatus == ModerationStatus.REJECTED) {
            updateConsultantAverages(rating.getConsultantId());
        }

        log.info("Rating moderated: {} with status: {}", ratingId, status);
        return savedRating;
    }

    @Override
    public ConsultantRating flagRatingForReview(UUID ratingId, UUID moderatorId, String reason) {
        log.info("Flagging rating: {} by moderator: {} for reason: {}", ratingId, moderatorId, reason);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        rating.moderate(moderatorId, ModerationStatus.FLAGGED, reason);
        rating.setIsPublished(false);

        return ratingRepository.save(rating);
    }

    @Override
    public void reportRating(UUID ratingId, UUID reportedBy, String reason) {
        log.info("Rating {} reported by user {} for reason: {}", ratingId, reportedBy, reason);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        rating.report();
        ratingRepository.save(rating);

        // Flag for review if too many reports
        if (rating.getReportedCount() >= 3) {
            log.warn("Rating {} has {} reports - flagging for review", ratingId, rating.getReportedCount());
            rating.setModerationStatus(ModerationStatus.UNDER_REVIEW);
            rating.setIsPublished(false);
            ratingRepository.save(rating);
        }
    }

    // ========================================
    // ENGAGEMENT
    // ========================================

    @Override
    public void voteHelpful(UUID ratingId, UUID userId) {
        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        rating.setHelpfulVotes(rating.getHelpfulVotes() + 1);
        rating.setTotalVotes(rating.getTotalVotes() + 1);
        ratingRepository.save(rating);

        log.debug("User {} voted helpful for rating {}", userId, ratingId);
    }

    @Override
    public ConsultantRating addConsultantResponse(UUID ratingId, String response, UUID consultantId) {
        log.info("Adding consultant response to rating: {} by consultant: {}", ratingId, consultantId);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        // Check authorization
        if (!rating.getConsultantId().equals(consultantId)) {
            throw new RatingAccessException("Consultant not authorized to respond to this rating");
        }

        // Prevent multiple responses
        if (rating.getConsultantResponse() != null) {
            throw new RatingValidationException("Consultant has already responded to this rating");
        }

        rating.addConsultantResponse(response);
        ConsultantRating savedRating = ratingRepository.save(rating);

        // Notify client about response
         notificationService.notifyRatingResponseAdded(savedRating);

        log.info("Consultant response added to rating: {}", ratingId);
        return savedRating;
    }

    @Override
    public ConsultantRating updateConsultantResponse(UUID ratingId, String response, UUID consultantId) {
        log.info("Updating consultant response for rating: {}", ratingId);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        if (!rating.getConsultantId().equals(consultantId)) {
            throw new RatingAccessException("Consultant not authorized to modify this response");
        }

        rating.setConsultantResponse(response);
        rating.setConsultantRespondedAt(LocalDateTime.now());

        return ratingRepository.save(rating);
    }

    @Override
    public void deleteConsultantResponse(UUID ratingId, UUID consultantId) {
        log.info("Deleting consultant response for rating: {}", ratingId);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        if (!rating.getConsultantId().equals(consultantId)) {
            throw new RatingAccessException("Consultant not authorized to delete this response");
        }

        rating.setConsultantResponse(null);
        rating.setConsultantRespondedAt(null);

        ratingRepository.save(rating);
    }

    // ========================================
    // ADMIN OPERATIONS
    // ========================================

    @Override
    public ConsultantRating featureRating(UUID ratingId, boolean featured) {
        log.info("Setting featured status for rating: {} to {}", ratingId, featured);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        if (featured && !rating.getIsPublished()) {
            throw new RatingValidationException("Only published ratings can be featured");
        }

        rating.setIsFeatured(featured);
        return ratingRepository.save(rating);
    }

    @Override
    public ConsultantRating verifyRating(UUID ratingId, UUID verifiedBy) {
        log.info("Verifying rating: {} by admin: {}", ratingId, verifiedBy);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        rating.setIsVerified(true);
        return ratingRepository.save(rating);
    }

    // ========================================
    // VALIDATION
    // ========================================

    @Override
    @Transactional(readOnly = true)
    public boolean canClientRateMission(UUID clientId, UUID missionId) {
        return ratingRepository.canClientRate(clientId, missionId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasClientRatedMission(UUID clientId, UUID missionId) {
        return ratingRepository.existsByClientIdAndMissionId(clientId, missionId);
    }

    @Override
    public ConsultantRating publishRating(UUID ratingId, UUID clientId) {
        log.info("Publishing rating: {} by client: {}", ratingId, clientId);

        ConsultantRating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException("Rating not found: " + ratingId));

        // Check authorization
        if (!rating.getClientId().equals(clientId)) {
            throw new RatingAccessException("Client not authorized to publish this rating");
        }

        // Check if rating is already published
        if (rating.getIsPublished()) {
            throw new RatingValidationException("Rating is already published");
        }

        // Rating must be approved or auto-approved
        if (rating.getModerationStatus() != ModerationStatus.APPROVED) {
            throw new RatingValidationException("Rating must be approved before publishing");
        }

        rating.setIsPublished(true);
        ConsultantRating savedRating = ratingRepository.save(rating);

        // Update consultant statistics
        updateConsultantAverages(rating.getConsultantId());

        log.info("Rating published: {}", ratingId);
        return savedRating;
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    private Mission validateMissionForRating(UUID missionId, UUID clientId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new RatingNotFoundException("Mission not found: " + missionId));

        // Mission must be completed
        if (mission.getStatus() != MissionStatus.COMPLETED) {
            throw new RatingValidationException("Mission must be completed before rating");
        }

        // Verify client is the one who created the mission
        if (!mission.getCreatedBy().equals(clientId)) {
            throw new RatingAccessException("Client not authorized to rate this mission");
        }

        return mission;
    }

    /**
     * Validates rating content for completeness and appropriateness.
     */
    private void validateRatingContent(ConsultantRating rating) {
        List<String> errors = new ArrayList<>();

        // Overall rating required
        if (rating.getOverallRating() == null) {
            errors.add("Overall rating is required");
        } else if (rating.getOverallRating().compareTo(BigDecimal.ONE) < 0
                || rating.getOverallRating().compareTo(BigDecimal.valueOf(5)) > 0) {
            errors.add("Overall rating must be between 1 and 5");
        }

        // Comment required and minimum length
        if (rating.getDetailedComment() == null || rating.getDetailedComment().trim().isEmpty()) {
            errors.add("Detailed comment is required");
        } else if (rating.getDetailedComment().trim().length() < 20) {
            errors.add("Comment must be at least 20 characters");
        } else if (rating.getDetailedComment().length() > 5000) {
            errors.add("Comment cannot exceed 5000 characters");
        }

        // Check for suspicious content
        if (containsSuspiciousContent(rating)) {
            errors.add("Content contains inappropriate or suspicious language");
        }

        // Throw exception if validation failed
        if (!errors.isEmpty()) {
            throw new RatingValidationException("Validation failed: " + String.join(", ", errors));
        }
    }

    /**
     * Checks rating content for suspicious or inappropriate words.
     */
    private boolean containsSuspiciousContent(ConsultantRating rating) {
        String[] suspiciousWords = {
                "spam", "fake", "scam", "fraud", "cheat", "lie", "liar",
                "terrible", "awful", "worst", "horrible", "disgusting"
        };

        String content = (
                (rating.getDetailedComment() != null ? rating.getDetailedComment() : "") + " " +
                        (rating.getTitle() != null ? rating.getTitle() : "") + " " +
                        (rating.getPositiveAspects() != null ? rating.getPositiveAspects() : "") + " " +
                        (rating.getNegativeAspects() != null ? rating.getNegativeAspects() : "")
        ).toLowerCase();

        for (String word : suspiciousWords) {
            if (content.contains(word)) {
                log.warn("Suspicious word detected in rating: {}", word);
                return true;
            }
        }

        return false;
    }

    /**
     * Updates consultant's average ratings and statistics.
     */
    @CacheEvict(value = "consultant-rating-stats", key = "#consultantId")
    public void updateConsultantAverages(UUID consultantId) {
        ConsultantRatingStats stats = ratingRepository.getConsultantRatingStats(consultantId)
                .orElse(new ConsultantRatingStats(0L, 0.0, 0.0, 0.0, 0.0, 0.0));

        // Update consultant profile via user service
        userService.updateConsultantRatingStats(consultantId, stats);

        log.debug("Updated consultant averages for: {}", consultantId);
    }

    /**
     * Calculates recommendation rate for a consultant.
     */
    private double calculateRecommendationRate(UUID consultantId) {
        Long totalRatings = ratingRepository.countByConsultantIdAndIsPublishedTrue(consultantId);
        if (totalRatings == 0) {
            return 0.0;
        }

        Long recommendedCount = ratingRepository.countByConsultantIdAndWouldRecommendTrueAndIsPublishedTrue(consultantId);
        return (recommendedCount * 100.0) / totalRatings;
    }
}