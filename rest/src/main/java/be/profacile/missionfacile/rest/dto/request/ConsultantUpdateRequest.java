package be.profacile.missionfacile.rest.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConsultantUpdateRequest(
    String nom,
    String prenom,
    BigDecimal tjm,
    LocalDate disponibleLe
) {
}
