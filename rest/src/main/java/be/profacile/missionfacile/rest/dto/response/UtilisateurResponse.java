package be.profacile.missionfacile.rest.dto.response;


import java.time.LocalDateTime;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record UtilisateurResponse(
        Long id,
        String email,
        LocalDateTime dateInscription
) {}
