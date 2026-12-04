package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.rest.dto.request.CreationOffreRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class CreationOffreMapper {

    public Offre toEntity(CreationOffreRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Offre entity = new Offre(request.titre(), request.description(), request.lieu(), request.dureeJours() == null ? 0 : request.dureeJours(), request.tjmMax(), null);
        return entity;
    }
}
