package be.profacile.missionfacile.domain.service.impl;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.ConflitMetierException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Entreprise;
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
        Entreprise entreprise = entrepriseConnectee(emailAuthentifie);
        if (donnees == null) throw new IllegalArgumentException("Données de l'offre requises");
        verifierChamps(donnees.getTitre(), donnees.getDescription(), donnees.getLieu(), donnees.getDureeJours(), donnees.getTjmMax());
        if (competenceIds == null || competenceIds.isEmpty() || competenceIds.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Au moins une compétence requise");
        }
        List<Competence> trouvees = competences.findAllById(competenceIds);
        if (trouvees.size() != competenceIds.size()) {
            throw new IllegalArgumentException("Une ou plusieurs compétences n'existent pas");
        }
        // Nouvelle offre : statut BROUILLON par défaut, propriétaire = entreprise connectée, aucun gestionnaire.
        Offre offre = new Offre(donnees.getTitre().strip(), donnees.getDescription().strip(), donnees.getLieu().strip(),
                donnees.getDureeJours(), donnees.getTjmMax(), entreprise);
        offre.setCompetences(new HashSet<>(trouvees));
        return chargerCompetences(offres.saveAndFlush(offre));
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : UC catalogue visiteur / filtre de visibilité.
    @Override
    public List<Offre> rechercherPubliees() {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Ajouter si nécessaire une recherche repository sur StatutOffre.PUBLIEE avec un test de persistance.
        // TODO 3. Ne retourner que les offres publiées ; ne pas inclure les brouillons ni celles en validation.
        // TODO 4. Retourner une liste vide si aucune publication ; prévoir pagination dans l’adaptateur REST.
        List<Offre> publiees = offres.findByStatut(StatutOffre.PUBLIEE);
        publiees.forEach(this::chargerCompetences);
        return publiees;
    }

    // Contrat de référence : OffreServiceExerciceTest (-Pexercices-services).
    // UML : UC détail public / alternative offre non publiée.
    @Override
    public Offre consulterPubliee(Long id) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger l’offre par id ; signaler une ressource introuvable si absente.
        // TODO 3. Exiger PUBLIEE pour cette lecture publique ; ne pas permettre la lecture d’un brouillon par simple devinette d’id.
        // TODO 4. Retourner l’offre à mapper en DTO public : aucune donnée de compte ou candidature.
        Offre offre = offres.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable"));
        if (offre.getStatut() != StatutOffre.PUBLIEE) {
            // Même réponse qu'une offre absente : on ne révèle pas l'existence d'un brouillon.
            throw new RessourceIntrouvableException("Offre introuvable");
        }
        return chargerCompetences(offre);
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
        Entreprise entreprise = entrepriseConnectee(emailAuthentifie);
        Offre offre = offres.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable"));
        if (!entreprise.getId().equals(offre.getEntreprise().getId())) {
            throw new AccesInterditException("Cette offre appartient à une autre entreprise");
        }
        if (offre.getStatut() != StatutOffre.BROUILLON) {
            throw new ConflitMetierException("Seule une offre BROUILLON peut être soumise");
        }
        if (offre.getCompetences().isEmpty()) {
            throw new ConflitMetierException("Une offre sans compétence ne peut pas être soumise");
        }
        verifierChamps(offre.getTitre(), offre.getDescription(), offre.getLieu(), offre.getDureeJours(), offre.getTjmMax());
        offre.soumettre();
        return chargerCompetences(offres.saveAndFlush(offre));
    }

    /** L'identité vient du JWT ; un consultant ou un gestionnaire n'est pas trouvé ici. */
    private Entreprise entrepriseConnectee(String email) {
        return entreprises.findByEmail(email)
                .orElseThrow(() -> new AccesInterditException("Compte entreprise requis"));
    }

    private static void verifierChamps(String titre, String description, String lieu, int dureeJours, BigDecimal tjmMax) {
        texte(titre, 150);
        texte(description, 10_000);
        texte(lieu, 255);
        if (dureeJours <= 0) throw new IllegalArgumentException("La durée doit être strictement positive");
        if (tjmMax == null || tjmMax.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Le TJM ne peut pas être négatif");
    }

    private static void texte(String valeur, int max) {
        if (valeur == null || valeur.isBlank() || valeur.length() > max) {
            throw new IllegalArgumentException("Champ obligatoire vide ou trop long");
        }
    }

    /** open-in-view est désactivé : les compétences sont chargées pendant la transaction. */
    private Offre chargerCompetences(Offre offre) {
        offre.getCompetences().size();
        return offre;
    }
}