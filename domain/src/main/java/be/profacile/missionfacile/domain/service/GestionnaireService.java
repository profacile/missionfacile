package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Offre;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface GestionnaireService {

    /** UC validation / état EN_VALIDATION → PUBLIEE. */
    Offre validerOffre(Long offreId, String emailAuthentifie);
}
