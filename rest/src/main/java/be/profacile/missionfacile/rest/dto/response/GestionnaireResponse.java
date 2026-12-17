package be.profacile.missionfacile.rest.dto.response;

import java.time.LocalDateTime;

public record GestionnaireResponse(
        Long id,
        String email,
        LocalDateTime dateInscription
) {}