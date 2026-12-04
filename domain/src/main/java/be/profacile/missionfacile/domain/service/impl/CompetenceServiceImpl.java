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
import be.profacile.missionfacile.domain.service.CompetenceService;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class CompetenceServiceImpl implements CompetenceService {
    private final CompetenceRepository competences;

    public CompetenceServiceImpl(CompetenceRepository competences) {
        this.competences = competences;
    }

    // UML : UC rechercher les compétences / référentiel partagé.
    @Override
    public List<Competence> rechercher(String libelle) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Si libelle est absent, retourner le référentiel ; sinon normaliser les espaces et rechercher sans tenir compte de la casse.
        // TODO 3. Utiliser findByLibelleIgnoreCase pour une recherche exacte ; documenter toute recherche partielle ajoutée au repository.
        // TODO 4. Retourner une liste vide sans correspondance, sans créer de compétence automatiquement.
        throw new UnsupportedOperationException("CompetenceService.rechercher à implémenter");
    }
}
