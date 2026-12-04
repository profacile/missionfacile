package be.profacile.missionfacile.domain.service.command;

import java.util.Set;
import java.math.BigDecimal;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record CreationOffre(String titre, String description, String lieu, Integer dureeJours, BigDecimal tjmMax, Set<Long> competenceIds) {
}
