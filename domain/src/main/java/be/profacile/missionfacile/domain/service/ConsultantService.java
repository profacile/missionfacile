package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.service.command.ModificationConsultant;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ConsultantService {

    /** UC consulter son profil consultant. */
    Consultant consulterMonProfil(String emailAuthentifie);

    /** Activité mise à jour du profil / relations compétences. */
    Consultant modifierMonProfil(ModificationConsultant commande, String emailAuthentifie);
}
