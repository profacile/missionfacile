package be.profacile.missionfacile.domain.service.command;

import java.util.Set;
import java.time.LocalDate;
import java.math.BigDecimal;

/** Données métier : le mapper REST construit cette commande après validation HTTP. */
public record ModificationConsultant(String nom, String prenom, BigDecimal tjm, LocalDate disponibleLe, Set<Long> competenceIds) {
}
