package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.rest.dto.request.CreationOffreRequest;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.dto.response.OffreResponse;

import org.springframework.stereotype.Component;

import java.util.Comparator;

/** Mapping REST pur : DTO ↔ entité, sans accès à la base. */
@Component
public class OffreMapper {
    private final CompetenceMapper competenceMapper;

    public OffreMapper(CompetenceMapper competenceMapper) {
        this.competenceMapper = competenceMapper;
    }

    public Offre toEntity(CreationOffreRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Offre entity =
                new Offre(
                        request.titre(),
                        request.description(),
                        request.lieu(),
                        request.dureeJours() == null ? 0 : request.dureeJours(),
                        request.tjmMax(),
                        null);
        return entity;
    }

    public OffreResponse toResponse(Offre entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new OffreResponse(
                entity.getId(),
                entity.getTitre(),
                entity.getDescription(),
                entity.getLieu(),
                entity.getDureeJours(),
                entity.getTjmMax(),
                entity.getStatut(),
                entity.getEntreprise() == null ? null : entity.getEntreprise().getId(),
                entity.getCompetences().stream()
                        .map(competenceMapper::toResponse)
                        .sorted(
                                Comparator.comparing(
                                        CompetenceResponse::libelle, String.CASE_INSENSITIVE_ORDER))
                        .toList());
    }
}
