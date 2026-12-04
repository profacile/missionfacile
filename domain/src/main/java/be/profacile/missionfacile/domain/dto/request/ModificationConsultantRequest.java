package be.profacile.missionfacile.domain.dto.request;

import java.util.Set;
import java.time.LocalDate;
import java.math.BigDecimal;

/** DTO d’entrée partagé par le contrôleur REST et le service. */
public record ModificationConsultantRequest(String nom, String prenom, BigDecimal tjm, LocalDate disponibleLe, Set<Long> competenceIds) {
}
