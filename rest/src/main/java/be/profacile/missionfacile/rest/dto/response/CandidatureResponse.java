package be.profacile.missionfacile.rest.dto.response;

import be.profacile.missionfacile.domain.model.StatutCandidature;
import java.time.LocalDateTime;

public record CandidatureResponse(
        Long id,
        String message,
        LocalDateTime dateCandidature,
        StatutCandidature statut,
        Long offreId,
        String offreTitre,
        Long consultantId,
        String consultantNom
) {}
