package be.profacile.missionfacile.domain.service;

import java.util.Set;
import be.profacile.missionfacile.domain.model.Consultant;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ConsultantService {

    /** UC consulter son profil consultant. */
    Consultant consulterMonProfil(String emailAuthentifie);

    /** Activité mise à jour du profil / relations compétences. */
    Consultant modifierMonProfil(Consultant donnees, Set<Long> competenceIds, String emailAuthentifie);
}
