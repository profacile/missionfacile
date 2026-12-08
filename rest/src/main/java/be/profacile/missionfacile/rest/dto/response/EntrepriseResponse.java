package be.profacile.missionfacile.rest.dto.response;

import java.time.LocalDateTime;

public record EntrepriseResponse(
        Long id,
        String email,
        String nom,
        String numeroTva,
        String secteur,
        LocalDateTime dateInscription
) {
}