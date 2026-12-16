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
public class SignContractRequest {

    @NotBlank(message = "Signature is required")
    private String signature;

    private String ipAddress;
}
