package be.profacile.missionfacile.rest.dto.response;

import be.profacile.missionfacile.domain.model.*;

import java.time.*;

/** Contrat de sortie explicite : aucune entité JPA ni donnée d’authentification. */
public record CompetenceResponse(Long id, String libelle) {}
