package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.*;

public record OffreValidationRequest(boolean acceptee, @NotBlank String commentaire) {}
