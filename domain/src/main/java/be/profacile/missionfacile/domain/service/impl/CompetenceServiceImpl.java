package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.model.Competence;
import java.util.Comparator;
import java.util.List;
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

    // Contrat de référence : CompetenceServiceExerciceTest (-Pexercices-services).
    // UML : UC rechercher les compétences / référentiel partagé.
    @Override
    public List<Competence> rechercher(String libelle) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Si libelle est absent, retourner le référentiel ; sinon normaliser les espaces et rechercher sans tenir compte de la casse.
        // TODO 3. Utiliser findByLibelleIgnoreCase pour une recherche exacte ; documenter toute recherche partielle ajoutée au repository.
        // TODO 4. Retourner une liste vide sans correspondance, sans créer de compétence automatiquement.
        if (libelle == null || libelle.isBlank()) {
            return competences.findAll().stream()
                    .sorted(Comparator.comparing(Competence::getLibelle, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }
        String normalise = libelle.strip().replaceAll("\\s+", " ");
        return competences.findByLibelleIgnoreCase(normalise).map(List::of).orElse(List.of());
    }
}