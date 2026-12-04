package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.rest.dto.request.ModificationConsultantRequest;
import org.springframework.stereotype.Component;

/** Mapping pur : aucune règle métier, aucun accès repository. */
@Component
public class ModificationConsultantMapper {

    public Consultant toEntity(ModificationConsultantRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Consultant entity = new Consultant();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setTjm(request.tjm());
        entity.setDisponibleLe(request.disponibleLe());
        return entity;
    }
}
