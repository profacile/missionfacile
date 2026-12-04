package be.profacile.missionfacile.rest.dto.request;

import java.util.Set;
import java.time.LocalDate;
import java.math.BigDecimal;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record ModificationConsultantRequest(String nom, String prenom, BigDecimal tjm, LocalDate disponibleLe, Set<Long> competenceIds) {
}
