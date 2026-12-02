package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.service.ModificationEntreprise;
import be.profacile.missionfacile.rest.dto.request.EntreprisePatchRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import org.springframework.stereotype.Component;

@Component
public class EntrepriseMapper {
    public ModificationEntreprise toCommande(EntreprisePatchRequest request) {
        return new ModificationEntreprise(request.nom(), request.numeroTva(), request.secteur());
    }
    public EntrepriseResponse toResponse(Entreprise entreprise) {
        return new EntrepriseResponse(entreprise.getId(), entreprise.getNom(), entreprise.getNumeroTva(), entreprise.getSecteur());
    }
}
