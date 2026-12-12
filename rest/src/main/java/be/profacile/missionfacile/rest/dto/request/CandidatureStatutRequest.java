package be.profacile.missionfacile.rest.dto.request;

import be.profacile.missionfacile.domain.model.StatutCandidature;
import jakarta.validation.constraints.NotNull;

public record CandidatureStatutRequest(
        @NotNull StatutCandidature statut
) {}
