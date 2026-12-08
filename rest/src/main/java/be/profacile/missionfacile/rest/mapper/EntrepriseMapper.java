package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.rest.dto.request.EntrepriseRequest;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EntrepriseMapper {

    public EntrepriseResponse toResponse(Entreprise entreprise) {
        return new EntrepriseResponse(
                entreprise.getId(),
                entreprise.getEmail(),
                entreprise.getNom(),
                entreprise.getNumeroTva(),
                entreprise.getSecteur(),
                entreprise.getDateInscription()
        );
    }

    public Entreprise toEntity(EntrepriseRequest request) {
        return new Entreprise(
                request.email(),
                request.motDePasse(),
                LocalDateTime.now(),
                request.nom(),
                request.numeroTva(),
                request.secteur()
        );
    }
}