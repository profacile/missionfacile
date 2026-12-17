package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import be.profacile.missionfacile.rest.dto.request.EntreprisePatchRequest;
import org.springframework.stereotype.Component;

@Component
public class EntrepriseMapper {
    public EntrepriseResponse toResponse(Entreprise entreprise) {
        return new EntrepriseResponse(entreprise.getId(), entreprise.getNom(), entreprise.getNumeroTva(), entreprise.getSecteur());
    }

    public Entreprise toEntity(EntreprisePatchRequest request) {
        if (request == null) throw new IllegalArgumentException("DTO requis");
        Entreprise entity = new Entreprise();
        entity.setNom(request.nom());
        entity.setNumeroTva(request.numeroTva());
        entity.setSecteur(request.secteur());
        return entity;
    }
}
