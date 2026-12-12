package be.profacile.missionfacile.rest.dto.response;

public record OffreValidationResponse(
        Long id,
        String statut,
        Long gestionnaireId
) {}
