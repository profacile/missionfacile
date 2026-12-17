package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseCreateRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String motDePasse,
        @NotBlank String nom,
        @NotBlank String numeroTva,
        @NotBlank String secteur
) {}