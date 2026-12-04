package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.model.Candidature;
import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.model.StatutCandidature;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.model.Utilisateur;
import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.BigDecimal;
import be.profacile.missionfacile.domain.service.command.ModificationEntreprise;
import be.profacile.missionfacile.domain.service.command.CreationOffre;
import be.profacile.missionfacile.domain.service.command.ModificationConsultant;
import be.profacile.missionfacile.domain.service.GestionnaireService;
import be.profacile.missionfacile.domain.repository.GestionnaireRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class GestionnaireServiceImpl implements GestionnaireService {
    private final GestionnaireRepository gestionnaires;
    private final OffreRepository offres;

    public GestionnaireServiceImpl(GestionnaireRepository gestionnaires, OffreRepository offres) {
        this.gestionnaires = gestionnaires;
        this.offres = offres;
    }

    // UML : UC validation / état EN_VALIDATION → PUBLIEE.
    @Override
    @Transactional
    public Offre validerOffre(Long offreId, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre gestionnaires.findByEmail(emailAuthentifie) : une entreprise ou un consultant ne peut pas valider.
        // TODO 3. Charger l’offre ou signaler une ressource absente ; prévoir une lecture verrouillée pour empêcher deux décisions concurrentes.
        // TODO 4. Exiger EN_VALIDATION ; tout autre état est un conflit et ne doit déclencher aucune sauvegarde.
        // TODO 5. Passer à PUBLIEE et affecter le gestionnaire connecté ; ne pas utiliser un gestionnaire choisi dans le JSON.
        // TODO 6. Enregistrer dans cette transaction ; aucune notification réelle n’est requise. Le refus et son motif restent à spécifier.
        throw new UnsupportedOperationException("GestionnaireService.validerOffre à implémenter");
    }
}
