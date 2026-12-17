package be.profacile.missionfacile.rest.dto.mapper;

import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.rest.dto.request.GestionnaireCreateRequest;
import be.profacile.missionfacile.rest.dto.response.GestionnaireResponse;
import org.springframework.stereotype.Component;

@Component
public class GestionnaireMapper {

    public Gestionnaire toEntity(GestionnaireCreateRequest req) {
        Gestionnaire g = new Gestionnaire();
        g.setEmail(req.email());
        g.setMotDePasse(req.motDePasse());
        return g;
    }

    public GestionnaireResponse toResponse(Gestionnaire g) {
        return new GestionnaireResponse(
                g.getId(),
                g.getEmail(),
                g.getDateInscription()
        );
    }
}