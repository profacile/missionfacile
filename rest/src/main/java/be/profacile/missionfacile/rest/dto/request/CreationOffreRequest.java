package be.profacile.missionfacile.rest.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

/** DTO HTTP d’entrée ; le mapper REST ne copie que les champs autorisés. */
public record CreationOffreRequest(
        @NotBlank @Size(max = 150) String titre,
        @NotBlank String description,
        @NotBlank @Size(max = 255) String lieu,
        @NotNull @Positive Integer dureeJours,
        @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal tjmMax,
        Set<Long> competenceIds) {}
