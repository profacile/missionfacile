package be.profacile.missionfacile.domain.service;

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

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface OffreService {

    /** UC déposer une offre / activité de validation / état initial BROUILLON. */
    Offre creer(CreationOffre commande, String emailAuthentifie);

    /** UC catalogue visiteur / filtre de visibilité. */
    List<Offre> rechercherPubliees();

    /** UC détail public / alternative offre non publiée. */
    Offre consulterPubliee(Long id);

    /** Diagramme d’états BROUILLON → EN_VALIDATION. */
    Offre soumettre(Long id, String emailAuthentifie);
}
