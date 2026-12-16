package be.smc.education.profacile.consultingservice.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RejectTimesheetRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
}
