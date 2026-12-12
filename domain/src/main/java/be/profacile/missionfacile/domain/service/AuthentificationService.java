package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.security.IdentiteCompte;
import be.profacile.missionfacile.domain.security.JetonConnexion;

public interface AuthentificationService {
    JetonConnexion connecter(String email, String motDePasse);

    IdentiteCompte consulter(String emailAuthentifie);
}
