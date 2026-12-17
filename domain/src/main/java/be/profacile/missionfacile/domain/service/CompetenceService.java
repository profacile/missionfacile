package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Competence;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface CompetenceService {

    /** UC rechercher les compétences / référentiel partagé. */
    List<Competence> rechercher(String libelle);
}
