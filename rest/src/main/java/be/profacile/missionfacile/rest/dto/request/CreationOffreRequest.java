package be.profacile.missionfacile.rest.dto.request;

import java.util.Set;
import java.math.BigDecimal;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationOffreRequest(String titre, String description, String lieu, Integer dureeJours, BigDecimal tjmMax, Set<Long> competenceIds) {
}
