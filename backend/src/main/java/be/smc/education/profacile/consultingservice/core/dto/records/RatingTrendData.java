package be.smc.education.profacile.consultingservice.core.dto.records;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Rating trend data over time.
 */
public record RatingTrendData(
        LocalDate date,
        BigDecimal avgRating,
        Long ratingCount
) {
    public Double avgRatingAsDouble() {
        return avgRating != null ? avgRating.doubleValue() : 0.0;
    }
}