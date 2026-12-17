package be.profacile.missionfacile.rest.mapper;

import be.profacile.missionfacile.domain.security.IdentiteCompte;
import be.profacile.missionfacile.domain.security.JetonConnexion;
import be.profacile.missionfacile.rest.dto.response.ConnexionResponse;
import be.profacile.missionfacile.rest.dto.response.IdentiteResponse;

import org.springframework.stereotype.Component;

@Component
public class AuthentificationMapper {
    public ConnexionResponse toResponse(JetonConnexion jeton) {
        return new ConnexionResponse(jeton.valeur(), "Bearer", jeton.expireDansSecondes());
    }

    public IdentiteResponse toResponse(IdentiteCompte compte) {
        return new IdentiteResponse(compte.id(), compte.email(), compte.role());
    }
}
