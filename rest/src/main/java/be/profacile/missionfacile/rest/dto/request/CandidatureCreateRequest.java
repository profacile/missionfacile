package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CandidatureCreateRequest(
        @NotBlank String message
) {}
