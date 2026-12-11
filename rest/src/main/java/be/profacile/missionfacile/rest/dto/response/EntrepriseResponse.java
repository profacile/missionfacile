package be.profacile.missionfacile.rest.dto.response;

public record EntrepriseResponse(
        Long id,
        String nom,
        String numeroTva,
        String secteur
) {}
