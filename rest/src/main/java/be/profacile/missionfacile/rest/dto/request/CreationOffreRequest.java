package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationOffreRequest(
        @NotBlank @Size(max = 150) String titre,
        @NotBlank String description,
        @NotBlank @Size(max = 255) String lieu,
        @NotNull @Positive Integer dureeJours,
        @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal tjmMax,
        Set<Long> competenceIds
) {}
