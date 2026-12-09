package be.profacile.missionfacile.rest.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Vue HTTP d'une offre : aucune entité JPA ni donnée de compte exposée. */
public record OffreResponse(Long id, String titre, String description, String lieu, int dureeJours,
                            BigDecimal tjmMax, String statut, Long entrepriseId,
                            List<CompetenceResponse> competences) { }