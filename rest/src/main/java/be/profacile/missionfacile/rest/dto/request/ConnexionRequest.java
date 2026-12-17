package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConnexionRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 72) String motDePasse
) {
    @Override
    public String toString() {
        return "ConnexionRequest[masque]";
    }
}
