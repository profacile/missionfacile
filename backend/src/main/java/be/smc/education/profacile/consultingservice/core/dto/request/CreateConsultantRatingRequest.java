package be.smc.education.profacile.consultingservice.core.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateConsultantRatingRequest {
    
    @NotNull(message = "Mission ID is required")
    private UUID missionId;
    
    @NotNull(message = "Consultant ID is required")
    private UUID consultantId;
    
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;
    
    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;
    
    @Size(max = 500, message = "Title must not exceed 500 characters")
    private String title;
}