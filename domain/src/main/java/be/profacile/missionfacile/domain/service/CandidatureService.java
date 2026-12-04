package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Candidature;
import be.profacile.missionfacile.domain.model.StatutCandidature;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface CandidatureService {

    /** UC candidature / états offre PUBLIEE et candidature RECUE. */
    Candidature postuler(Long offreId, String message, String emailAuthentifie);

    /** UC suivi des candidatures / deux acteurs et périmètres. */
    List<Candidature> rechercherAccessibles(String emailAuthentifie);

    /** Diagramme d’états de candidature / décision par l’entreprise propriétaire. */
    Candidature changerStatut(Long id, StatutCandidature cible, String emailAuthentifie);
}
