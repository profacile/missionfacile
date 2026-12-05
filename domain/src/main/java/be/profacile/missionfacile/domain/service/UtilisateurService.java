package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Utilisateur;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface UtilisateurService {

    /** Acteur inscrit / identité commune des spécialisations UML. */
    Utilisateur consulterCompteConnecte(String emailAuthentifie);
}
