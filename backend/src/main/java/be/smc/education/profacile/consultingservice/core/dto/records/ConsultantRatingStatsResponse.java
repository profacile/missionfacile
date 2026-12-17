package be.smc.education.profacile.consultingservice.core.dto.records;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultantRatingStatsResponse {
    private UUID consultantId;
    private Long totalRatings;
    private Double averageRating;
    private Double avgCommunicationScore;
    private Double avgProfessionalismScore;
    private Double avgExpertiseScore;
    private Double avgTimelinessScore;
}