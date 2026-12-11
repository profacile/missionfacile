package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.model.Utilisateur;
import be.profacile.missionfacile.rest.dto.response.UtilisateurResponse;
import org.springframework.stereotype.Component;

@Component
public class UtilisateurMapper {
    public UtilisateurResponse toResponse(Utilisateur entity) {
        if (entity == null) throw new IllegalArgumentException("Entité requise");
        return new UtilisateurResponse(
                entity.getId(), entity.getEmail(), entity.getDateInscription());
    }
}
