package be.profacile.missionfacile.domain.service;

import java.util.Set;
import be.profacile.missionfacile.domain.model.Offre;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface OffreService {

    /** UC déposer une offre / activité de validation / état initial BROUILLON. */
    Offre creer(Offre donnees, Set<Long> competenceIds, String emailAuthentifie);

    /** UC catalogue visiteur / filtre de visibilité. */
    List<Offre> rechercherPubliees();

    /** UC détail public / alternative offre non publiée. */
    Offre consulterPubliee(Long id);

    /** Diagramme d’états BROUILLON → EN_VALIDATION. */
    Offre soumettre(Long id, String emailAuthentifie);
}
