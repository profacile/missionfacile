package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record ModificationConsultantRequest(
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*") String nom,
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*") String prenom,
        @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal tjm,
        LocalDate disponibleLe,
        Set<Long> competenceIds
) {}
