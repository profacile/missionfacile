package be.smc.education.profacile.consultingservice.core.dto.records;

// Distribution
public record RatingDistribution(
        Long fiveStars,
        Long fourStars,
        Long threeStars,
        Long twoStars,
        Long oneStar
) {
}
