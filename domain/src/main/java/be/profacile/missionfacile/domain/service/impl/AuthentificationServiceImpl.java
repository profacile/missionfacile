package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AuthentificationException;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.model.Utilisateur;
import be.profacile.missionfacile.domain.repository.UtilisateurRepository;
import be.profacile.missionfacile.domain.security.EmissionJeton;
import be.profacile.missionfacile.domain.security.IdentiteCompte;
import be.profacile.missionfacile.domain.security.JetonConnexion;
import be.profacile.missionfacile.domain.security.RoleCompte;
import be.profacile.missionfacile.domain.security.VerificationMotDePasse;
import be.profacile.missionfacile.domain.service.AuthentificationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@Transactional(readOnly = true)
public class AuthentificationServiceImpl implements AuthentificationService {
    private final UtilisateurRepository utilisateurs;
    private final VerificationMotDePasse motsDePasse;
    private final EmissionJeton jetons;

    public AuthentificationServiceImpl(
            UtilisateurRepository utilisateurs,
            VerificationMotDePasse motsDePasse,
            EmissionJeton jetons) {
        this.utilisateurs = utilisateurs;
        this.motsDePasse = motsDePasse;
        this.jetons = jetons;
    }

    @Override
    public JetonConnexion connecter(String email, String motDePasse) {
        if (email == null
                || email.isBlank()
                || email.length() > 255
                || motDePasse == null
                || motDePasse.isBlank()
                || motDePasse.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Identifiants invalides");
        var compte = utilisateurs.findByEmail(email.strip()).orElse(null);
        // Même vérification coûteuse pour un compte inconnu ; aucune distinction dans la réponse.
        boolean valide =
                motsDePasse.correspond(motDePasse, compte == null ? null : compte.getMotDePasse());
        if (compte == null || !valide) throw new AuthentificationException();
        return jetons.emettre(identite(compte));
    }

    @Override
    public IdentiteCompte consulter(String emailAuthentifie) {
        if (emailAuthentifie == null || emailAuthentifie.isBlank())
            throw new AuthentificationException();
        return identite(
                utilisateurs
                        .findByEmail(emailAuthentifie)
                        .orElseThrow(AuthentificationException::new));
    }

    private IdentiteCompte identite(Utilisateur compte) {
        RoleCompte role;
        if (compte instanceof Consultant) role = RoleCompte.CONSULTANT;
        else if (compte instanceof Entreprise) role = RoleCompte.ENTREPRISE;
        else if (compte instanceof Gestionnaire) role = RoleCompte.GESTIONNAIRE;
        else throw new AuthentificationException();
        return new IdentiteCompte(compte.getId(), compte.getEmail(), role);
    }
}
