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
import be.profacile.missionfacile.domain.service.EntrepriseService;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {
    private final EntrepriseRepository entreprises;

    public EntrepriseServiceImpl(EntrepriseRepository entreprises) {
        this.entreprises = entreprises;
    }

    // UML : UC profil entreprise / séquence identité → entreprise.
    @Override
    public Entreprise consulter(Long id, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Résoudre entreprises.findByEmail(emailAuthentifie) depuis le principal authentifié ; refuser un acteur qui n’est pas une entreprise.
        // TODO 3. Comparer son id avec id avant toute réponse : seul son propre profil est consultable dans PFD-79.
        // TODO 4. Retourner le profil à mapper en DTO sans motDePasse ; ne pas exposer Utilisateur directement.
        throw new UnsupportedOperationException("EntrepriseService.consulter à implémenter");
    }

    // UML : Activité modifier son profil / alternative TVA déjà utilisée.
    @Override
    @Transactional
    public Entreprise modifier(Long id, String emailAuthentifie, ModificationEntreprise commande) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Réutiliser consulter(id, emailAuthentifie) pour contrôler le propriétaire ; valider commande non nulle.
        // TODO 3. Pour chaque champ non nul, valider texte non blanc et longueur du modèle ; null conserve la valeur actuelle (PATCH).
        // TODO 4. Si la TVA change, rechercher une autre entreprise portant cette TVA ; refuser le doublon et conserver la contrainte SQL.
        // TODO 5. Affecter uniquement nom, numeroTva et secteur après tous les contrôles ; ne pas modifier identité, email ou hash.
        // TODO 6. Sauvegarder et retourner le profil ; mapper la violation d’unicité concurrente en conflit au niveau partagé.
        throw new UnsupportedOperationException("EntrepriseService.modifier à implémenter");
    }
}
