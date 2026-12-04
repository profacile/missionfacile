package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.dto.request.ModificationConsultantRequest;
import be.profacile.missionfacile.domain.service.ConsultantService;
import be.profacile.missionfacile.domain.repository.ConsultantRepository;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import org.springframework.transaction.annotation.Transactional;

/** Exercice : remplacer les TODO par le comportement des scénarios UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ConsultantServiceImpl implements ConsultantService {
    private final ConsultantRepository consultants;
    private final CompetenceRepository competences;

    public ConsultantServiceImpl(ConsultantRepository consultants, CompetenceRepository competences) {
        this.consultants = consultants;
        this.competences = competences;
    }

    // UML : UC consulter son profil consultant.
    @Override
    public Consultant consulterMonProfil(String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Charger consultants.findByEmail(emailAuthentifie), issu du principal et jamais d’un paramètre public libre.
        // TODO 3. Refuser si ce compte n’est pas consultant ; retourner uniquement son profil au mapper dédié.
        // TODO 4. Exclure hash et données des autres comptes dans le DTO et les logs.
        throw new UnsupportedOperationException("ConsultantService.consulterMonProfil à implémenter");
    }

    // UML : Activité mise à jour du profil / relations compétences.
    @Override
    @Transactional
    public Consultant modifierMonProfil(ModificationConsultantRequest request, String emailAuthentifie) {
        // TODO 1. Relire le scénario nominal, ses alternatives et la garde du diagramme d’états ; écrire les tests succès/refus de ce parcours.
        // TODO 2. Réutiliser consulterMonProfil ; valider request et les champs non nuls (PATCH).
        // TODO 3. Contrôler nom/prénom, TJM non négatif et disponibilité renseignée si modifiée ; ne pas modifier email ou motDePasse ici.
        // TODO 4. Si competenceIds est non nul, charger chaque compétence ; refuser une référence absente avant toute mutation.
        // TODO 5. Mettre à jour uniquement les champs autorisés ; sauvegarder puis retourner le profil à mapper.
        throw new UnsupportedOperationException("ConsultantService.modifierMonProfil à implémenter");
    }
}
