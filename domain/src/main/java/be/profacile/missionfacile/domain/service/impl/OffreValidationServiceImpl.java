package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.repository.GestionnaireRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.service.OffreValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OffreValidationServiceImpl implements OffreValidationService {
    private final OffreRepository offres;
    private final GestionnaireRepository gestionnaires;
    public OffreValidationServiceImpl(OffreRepository offres, GestionnaireRepository gestionnaires) {
        this.offres = offres; this.gestionnaires = gestionnaires;
    }
    @Transactional
    @Override
    public Offre valider(Long id, String emailAuthentifie) {
        Gestionnaire gestionnaire = gestionnaires.findByEmail(emailAuthentifie)
            .orElseThrow(() -> new AccesInterditException("Compte gestionnaire requis"));
        Offre offre = offres.findForValidation(id)
            .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable"));
        if (offre.getStatut() != StatutOffre.EN_VALIDATION) {
            throw new ConflitMetierException("Seule une offre EN_VALIDATION peut être publiée");
        }
        offre.publier();
        offre.setGestionnaire(gestionnaire);
        return offres.saveAndFlush(offre);
    }
}
