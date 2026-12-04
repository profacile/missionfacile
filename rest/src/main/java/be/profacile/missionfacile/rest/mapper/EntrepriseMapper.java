package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import org.springframework.stereotype.Component;

@Component
public class EntrepriseMapper {
    public EntrepriseResponse toResponse(Entreprise entreprise) {
        return new EntrepriseResponse(entreprise.getId(), entreprise.getNom(), entreprise.getNumeroTva(), entreprise.getSecteur());
    }
}
