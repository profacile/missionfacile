package be.smc.education.profacile.consultingservice.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SelectConsultantRequest {

    @NotNull(message = "Application ID is required")
    private UUID applicationId;

    private String reason;
}
