package be.profacile.missionfacile.domain.service;

import be.profacile.missionfacile.domain.dto.request.EntreprisePatchRequest;
import be.profacile.missionfacile.domain.model.Entreprise;

/** Contrat de l’exemple PFD-79 ; implémentation complète conservée dans service.impl. */
public interface EntrepriseService {
    Entreprise consulter(Long id, String emailAuthentifie);
    Entreprise modifier(Long id, String emailAuthentifie, EntreprisePatchRequest request);
}
