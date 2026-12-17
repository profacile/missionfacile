package be.smc.education.profacile.consultingservice.core.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ConsultantRatingResponse {
    
    private UUID id;
    private UUID missionId;
    private UUID consultantId;
    private UUID clientId;
    private String clientName;
    private Integer rating;
    private String title;
    private String comment;
    private String consultantResponse;
    private Integer helpfulVotes;
    private boolean published;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime respondedAt;
}