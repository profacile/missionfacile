package be.profacile.missionfacile.rest.dto.response;

import be.profacile.missionfacile.domain.model.StatutOffre;

import java.math.BigDecimal;
import java.util.List;

/** Vue publique explicite ; aucune entité JPA ni donnée de compte. */
public record OffreResponse(
        Long id,
        String titre,
        String description,
        String lieu,
        int dureeJours,
        BigDecimal tjmMax,
        StatutOffre statut,
        Long entrepriseId,
        List<CompetenceResponse> competences
) {}
