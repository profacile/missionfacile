package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.dto.request.ModificationConsultantRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ConsultantService {

    /** UC consulter son profil consultant. */
    Consultant consulterMonProfil(String emailAuthentifie);

    /** Activité mise à jour du profil / relations compétences. */
    Consultant modifierMonProfil(ModificationConsultantRequest request, String emailAuthentifie);
}
