package be.smc.education.profacile.consultingservice.core.dto.records;

/**
 * Sentiment analysis for consultant ratings.
 */
public record SentimentAnalysis(
        Long recommendCount,
        Long wouldHireAgainCount,
        Long totalRatings
) {
    /**
     * Calculate recommendation rate percentage.
     */
    public double recommendationRate() {
        return totalRatings > 0 ? (recommendCount * 100.0) / totalRatings : 0.0;
    }

    /**
     * Calculate rehire rate percentage.
     */
    public double rehireRate() {
        return totalRatings > 0 ? (wouldHireAgainCount * 100.0) / totalRatings : 0.0;
    }

    /**
     * Get formatted recommendation rate.
     */
    public String formattedRecommendationRate() {
        return String.format("%.1f%%", recommendationRate());
    }

    /**
     * Get formatted rehire rate.
     */
    public String formattedRehireRate() {
        return String.format("%.1f%%", rehireRate());
    }
}