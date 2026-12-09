package be.profacile.missionfacile.rest.dto.request;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.math.BigDecimal;


/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationOffreRequest(
        @NotBlank @Size(max = 150) String titre,
        @NotBlank @Size(max = 10000) String description,
        @NotBlank @Size(max = 255) String lieu,
        @NotNull @Positive Integer dureeJours,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal tjmMax,
        @NotEmpty Set<@NotNull Long> competenceIds) {
}


