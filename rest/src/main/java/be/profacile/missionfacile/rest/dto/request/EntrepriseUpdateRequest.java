package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.*;

public record EntrepriseUpdateRequest(
        @NotBlank @Size(max = 80) String nom,
        @NotBlank String adresse,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 20) String telephone) {}
