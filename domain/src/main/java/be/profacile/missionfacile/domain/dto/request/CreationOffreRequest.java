package be.profacile.missionfacile.domain.dto.request;

import java.util.Set;
import java.math.BigDecimal;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record CreationOffreRequest(String titre, String description, String lieu, Integer dureeJours, BigDecimal tjmMax, Set<Long> competenceIds) {
}
