package be.profacile.missionfacile.domain.service.impl;

import be.profacile.missionfacile.domain.model.Competence;
import be.profacile.missionfacile.domain.model.Consultant;
import be.profacile.missionfacile.domain.model.Entreprise;
import be.profacile.missionfacile.domain.model.Gestionnaire;
import be.profacile.missionfacile.domain.model.Offre;
import be.profacile.missionfacile.domain.repository.CompetenceRepository;
import be.profacile.missionfacile.domain.repository.ConsultantRepository;
import be.profacile.missionfacile.domain.repository.EntrepriseRepository;
import be.profacile.missionfacile.domain.repository.GestionnaireRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.service.InitialisationLocaleService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@Profile("local")
public class InitialisationLocaleServiceImpl implements InitialisationLocaleService {
    private final EntrepriseRepository entreprises;
    private final ConsultantRepository consultants;
    private final GestionnaireRepository gestionnaires;
    private final CompetenceRepository competences;
    private final OffreRepository offres;

    public InitialisationLocaleServiceImpl(
            EntrepriseRepository entreprises,
            ConsultantRepository consultants,
            GestionnaireRepository gestionnaires,
            CompetenceRepository competences,
            OffreRepository offres) {
        this.entreprises = entreprises;
        this.consultants = consultants;
        this.gestionnaires = gestionnaires;
        this.competences = competences;
        this.offres = offres;
    }

    @Override
    @Transactional
    public void initialiser(String hash) {
        if (hash == null || !hash.startsWith("$2"))
            throw new IllegalArgumentException("Hash de démonstration requis");
        var entreprise =
                entreprises
                        .findByEmail("entreprise@example.invalid")
                        .orElseGet(
                                () ->
                                        entreprises.saveAndFlush(
                                                new Entreprise(
                                                        "entreprise@example.invalid",
                                                        hash,
                                                        LocalDateTime.now(),
                                                        "Entreprise Démo",
                                                        "TVA-RECETTE-1",
                                                        "IT")));
        entreprises
                .findByEmail("autre@example.invalid")
                .orElseGet(
                        () ->
                                entreprises.saveAndFlush(
                                        new Entreprise(
                                                "autre@example.invalid",
                                                hash,
                                                LocalDateTime.now(),
                                                "Autre Démo",
                                                "TVA-RECETTE-2",
                                                "IT")));
        var competence =
                competences
                        .findByLibelleIgnoreCase("Java")
                        .orElseGet(() -> competences.saveAndFlush(new Competence("Java")));
        if (consultants.findByEmail("alex.dupont@example.invalid").isEmpty()) {
            var c = new Consultant();
            c.setEmail("alex.dupont@example.invalid");
            c.setMotDePasse(hash);
            c.setDateInscription(LocalDateTime.now());
            c.setNom("Dupont");
            c.setPrenom("Alex");
            c.setTjm(new BigDecimal("500.00"));
            c.setDisponibleLe(LocalDate.now());
            c.setCompetences(Set.of(competence));
            consultants.saveAndFlush(c);
        }
        if (gestionnaires.findByEmail("gestion@example.invalid").isEmpty())
            gestionnaires.saveAndFlush(
                    new Gestionnaire("gestion@example.invalid", hash, LocalDateTime.now()));
        if (offres.findByEntrepriseId(entreprise.getId()).isEmpty()) {
            var offre =
                    new Offre(
                            "Mission Java fictive",
                            "Mission de recette",
                            "Bruxelles",
                            20,
                            new BigDecimal("600.00"),
                            entreprise);
            offre.setCompetences(Set.of(competence));
            offre.soumettre();
            offres.saveAndFlush(offre);
        }
    }
}
