package be.profacile.missionfacile.domain.service.impl;

import static be.profacile.missionfacile.domain.service.impl.ReglesMetier.*;

import be.profacile.missionfacile.domain.exception.AccesInterditException;
import be.profacile.missionfacile.domain.exception.RessourceIntrouvableException;
import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.service.OffreService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class OffreServiceImpl implements OffreService {
    private final OffreRepository offres;
    private final EntrepriseRepository entreprises;
    private final CompetenceRepository competences;

    public OffreServiceImpl(
            OffreRepository offres,
            EntrepriseRepository entreprises,
            CompetenceRepository competences) {
        this.offres = offres;
        this.entreprises = entreprises;
        this.competences = competences;
    }

    // UML : UC déposer une offre / activité de validation / état initial BROUILLON.
    @Override
    @Transactional
    public Offre creer(Offre donnees, Set<Long> competenceIds, String emailAuthentifie) {
        var entreprise =
                entreprises
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Compte entreprise requis"));
        exiger(donnees != null, "Offre requise");
        String titre = texte(donnees.getTitre(), 150);
        String description = texte(donnees.getDescription(), 10_000);
        String lieu = texte(donnees.getLieu(), 255);
        exiger(donnees.getDureeJours() > 0, "Durée positive requise");
        prix(donnees.getTjmMax());
        Set<Competence> chargees = new HashSet<>();
        exiger(
                competenceIds != null && !competenceIds.isEmpty(),
                "Au moins une compétence requise");
        for (Long id : competenceIds) chargees.add(reference(competences.findById(idValide(id))));
        Offre offre =
                new Offre(
                        titre,
                        description,
                        lieu,
                        donnees.getDureeJours(),
                        donnees.getTjmMax(),
                        entreprise);
        offre.setCompetences(chargees);
        offre.setStatut(StatutOffre.BROUILLON);
        offre.setGestionnaire(null);
        return offres.saveAndFlush(offre);
    }

    // UML : UC catalogue visiteur / filtre de visibilité.
    @Override
    public List<Offre> rechercherPubliees() {
        return offres.findByStatut(StatutOffre.PUBLIEE);
    }

    // UML : UC détail public / alternative offre non publiée.
    @Override
    public Offre consulterPubliee(Long id) {
        Offre offre = reference(offres.findById(idValide(id)));
        if (offre.getStatut() != StatutOffre.PUBLIEE)
            throw new RessourceIntrouvableException("Offre introuvable");
        return offre;
    }

    // UML : Diagramme d’états BROUILLON → EN_VALIDATION.
    @Override
    @Transactional
    public Offre soumettre(Long id, String emailAuthentifie) {
        var entreprise =
                entreprises
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Compte entreprise requis"));
        Offre offre = reference(offres.findForValidation(idValide(id)));
        if (!Objects.equals(offre.getEntreprise().getId(), entreprise.getId()))
            throw new AccesInterditException("Offre d’une autre entreprise");
        etat(offre.getStatut() == StatutOffre.BROUILLON, "Seul un brouillon peut être soumis");
        texte(offre.getTitre(), 150);
        texte(offre.getDescription(), 10_000);
        texte(offre.getLieu(), 255);
        exiger(offre.getDureeJours() > 0, "Durée positive requise");
        prix(offre.getTjmMax());
        etat(
                !offre.getCompetences().isEmpty(),
                "Une offre sans compétence ne peut pas être soumise");
        offre.soumettre();
        return offres.saveAndFlush(offre);
    }
}
