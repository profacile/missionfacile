package be.profacile.missionfacile.rest.dto.request;

public record OffreValidationRequest(
        boolean acceptee,
        String commentaire
) {}