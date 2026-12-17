package be.profacile.missionfacile.rest.dto.response;



/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record CompetenceResponse(
        Long id,
        String libelle
) {}
