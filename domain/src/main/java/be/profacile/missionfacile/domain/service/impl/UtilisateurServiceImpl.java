package be.profacile.missionfacile.domain.service.impl;

import static be.profacile.missionfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.model.Utilisateur;
import be.profacile.missionfacile.domain.repository.UtilisateurRepository;
import be.profacile.missionfacile.domain.service.UtilisateurService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    // UML : Acteur inscrit / identité commune des spécialisations UML.
    @Override
    public Utilisateur consulterCompteConnecte(String emailAuthentifie) {
        return utilisateurs
                .findByEmail(identite(emailAuthentifie))
                .orElseThrow(() -> new AccesInterditException("Compte inscrit requis"));
    }
}
