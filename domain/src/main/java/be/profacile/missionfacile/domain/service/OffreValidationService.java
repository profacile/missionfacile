package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.model.Offre;

/** Contrat de l’exemple PFD-79 ; implémentation complète conservée dans service.impl. */
public interface OffreValidationService {
    Offre valider(Long id, String emailAuthentifie);
}
