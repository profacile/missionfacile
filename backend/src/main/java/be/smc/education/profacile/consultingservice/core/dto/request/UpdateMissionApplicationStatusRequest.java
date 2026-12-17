package be.smc.education.profacile.consultingservice.core.dto.request;

import be.smc.education.profacile.consultingservice.core.entity.enums.MissionApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO for updating application status
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMissionApplicationStatusRequest {

    @NotNull(message = "Status is required")
    private MissionApplicationStatus newStatus;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;  // For rejection or withdrawal
}
