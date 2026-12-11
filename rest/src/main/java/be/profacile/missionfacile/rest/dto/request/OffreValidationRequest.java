package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OffreValidationRequest(
        boolean acceptee,
        @NotBlank String commentaire
) {}
