package be.profacile.missionfacile.rest.dto.mapper;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.rest.dto.request.EntrepriseCreateRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import org.springframework.stereotype.Component;

@Component
public class EntrepriseMapper {

    public Entreprise toEntity(EntrepriseCreateRequest req) {
        Entreprise e = new Entreprise();
        e.setEmail(req.email());
        e.setMotDePasse(req.motDePasse());
        e.setNom(req.nom());
        e.setNumeroTva(req.numeroTva());
        e.setSecteur(req.secteur());
        return e;
    }

    public EntrepriseResponse toResponse(Entreprise e) {
        return new EntrepriseResponse(
                e.getId(),
                e.getEmail(),
                e.getNom(),
                e.getNumeroTva(),
                e.getSecteur(),
                e.getDateInscription()
        );
    }
}