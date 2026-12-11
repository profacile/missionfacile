package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.dto.response.OffreResponse;
import java.util.Comparator;
import org.springframework.stereotype.Component;

/** Mapping pur de sortie : aucune règle métier, aucun accès repository, aucune donnée de compte. */
@Component
public class OffreMapper {
    private final CompetenceMapper competenceMapper;

    public OffreMapper(CompetenceMapper competenceMapper) {
        this.competenceMapper = competenceMapper;
    }

    public OffreResponse toResponse(Offre offre) {
        var competences = offre.getCompetences().stream()
                .map(competenceMapper::toResponse)
                .sorted(Comparator.comparing(CompetenceResponse::libelle))
                .toList();
        return new OffreResponse(offre.getId(), offre.getTitre(), offre.getDescription(), offre.getLieu(),
                offre.getDureeJours(), offre.getTjmMax(), offre.getStatut().name(),
                offre.getEntreprise().getId(), competences);
    }
}