package be.profacile.missionfacile.rest.dto.request;

import be.profacile.missionfacile.domain.model.StatutCandidature;

public record CandidatureStatutRequest(
    StatutCandidature statut
) {
}
