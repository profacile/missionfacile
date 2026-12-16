package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;

/**
 * Comprehensive rating statistics for a consultant.
 */
public record ConsultantRatingStats(
        Long totalRatings,
        Double averageRating,
        Double avgCommunicationScore,
        Double avgProfessionalismScore,
        Double avgExpertiseScore,
        Double avgTimelinessScore
) {
    /**
     * Get formatted average rating (2 decimals).
     */
    public String formattedAverageRating() {
        return averageRating != null ? String.format("%.2f", averageRating) : "0.00";
    }

    /**
     * Convert to BigDecimal if needed.
     */
    public BigDecimal averageRatingAsBigDecimal() {
        return averageRating != null ? BigDecimal.valueOf(averageRating) : BigDecimal.ZERO;
    }
}