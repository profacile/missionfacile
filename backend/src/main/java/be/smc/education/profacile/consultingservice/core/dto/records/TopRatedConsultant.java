package be.smc.education.profacile.consultingservice.core.dto.records;

import java.util.UUID;

// Top consultants
public record TopRatedConsultant(
        UUID consultantId,
        Double ratingCount,
        Double avgRating,
        Long totalHelpfulVotes
) {
}
