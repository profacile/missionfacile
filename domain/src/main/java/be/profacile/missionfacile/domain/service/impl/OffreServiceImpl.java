package be.profacile.missionfacile.domain.service.impl;

import java.util.Set;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.model.Offre;
import java.util.List;
import be.profacile.missionfacile.domain.service.OffreService;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class OffreServiceImpl implements OffreService {
    private final OffreRepository offres;
    private final EntrepriseRepository entreprises;
    private final CompetenceRepository competences;

    public OffreServiceImpl(OffreRepository offres, EntrepriseRepository entreprises, CompetenceRepository competences) {
        this.offres = offres;
        this.entreprises = entreprises;
        this.competences = competences;
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : UC déposer une offre / activité de validation / état initial BROUILLON.
    @Override
    @Transactional
    public Offre creer(Offre donnees, Set<Long> competenceIds, String emailAuthentifie) {
        // TODO : donnees vient du mapper REST ; vérifier ses champs métier. Les relations sont chargées via les identifiants séparés, jamais acceptées aveuglément.
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre l’entreprise à partir de emailAuthentifie ; refuser consultant ou gestionnaire.
        // TODO 3. Valider titre, description, lieu non blancs et limites JPA, durée strictement positive, TJM non négatif avec BigDecimal.compareTo.
        // TODO 4. Charger toutes les compétences demandées et vérifier qu’aucun identifiant n’est absent ; ne pas construire de fausses références.
        // TODO 5. Créer l’offre reliée à cette entreprise ; fixer BROUILLON et gestionnaire absent côté serveur.
        // TODO 6. Sauvegarder atomiquement ; aucune publication ou notification avant la validation du gestionnaire.
        throw new UnsupportedOperationException("OffreService.creer à implémenter");
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : UC catalogue visiteur / filtre de visibilité.
    @Override
    public List<Offre> rechercherPubliees() {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Ajouter si nécessaire une recherche repository sur StatutOffre.PUBLIEE avec un test de persistance.
        // TODO 3. Ne retourner que les offres publiées ; ne pas inclure les brouillons ni celles en validation.
        // TODO 4. Retourner une liste vide si aucune publication ; prévoir pagination dans l’adaptateur REST.
        throw new UnsupportedOperationException("OffreService.rechercherPubliees à implémenter");
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : UC détail public / alternative offre non publiée.
    @Override
    public Offre consulterPubliee(Long id) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger l’offre par id ; signaler une ressource introuvable si absente.
        // TODO 3. Exiger PUBLIEE pour cette lecture publique ; ne pas permettre la lecture d’un brouillon par simple devinette d’id.
        // TODO 4. Retourner l’offre à mapper en DTO public : aucune donnée de compte ou candidature.
        throw new UnsupportedOperationException("OffreService.consulterPubliee à implémenter");
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : Diagramme d’états BROUILLON → EN_VALIDATION.
    @Override
    @Transactional
    public Offre soumettre(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre l’entreprise connectée et charger son offre ; vérifier la propriété via offre.entreprise.
        // TODO 3. Exiger BROUILLON et vérifier à nouveau les champs et compétences requis avant la transition.
        // TODO 4. Passer à EN_VALIDATION ; ne pas publier et ne pas choisir un gestionnaire arbitraire.
        // TODO 5. Sauvegarder avec protection contre une transition concurrente ; tester le refus depuis PUBLIEE.
        throw new UnsupportedOperationException("OffreService.soumettre à implémenter");
    }
}
