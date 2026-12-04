package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.service.GestionnaireService;
import be.profacile.missionfacile.domain.service.OffreValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** PFD-79 : réutilise la validation complète, sans dupliquer sa règle métier. */
@Service
@Transactional(readOnly = true)
public class GestionnaireServiceImpl implements GestionnaireService {
    private final OffreValidationService validation;

    public GestionnaireServiceImpl(OffreValidationService validation) {
        this.validation = validation;
    }

    @Override
    @Transactional
    public Offre validerOffre(Long offreId, String emailAuthentifie) {
        // UML : acteur gestionnaire → contrôle EN_VALIDATION → PUBLIEE.
        // La méthode existante contrôle identité, état, verrou et sauvegarde ; ses tests sont conservés.
        return validation.valider(offreId, emailAuthentifie);
    }
}
