package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.domain.exception.*;
import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;
import be.profacile.missionfacile.domain.service.*;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.mapper.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@SpringBootTest
@Import(Pfd79ApiTest.Tokens.class)
@Transactional
class ServicesParcoursTest {
    @Autowired EntrepriseRepository entreprises;
    @Autowired GestionnaireRepository gestionnaires;
    @Autowired CompetenceRepository competences;
    @Autowired OffreService offres;
    @Autowired OffreValidationService validation;
    @Autowired OffreRepository offreRepo;
    @Autowired OffreMapper mapper;
    String email, admin;
    Long entrepriseId, competenceId;

    @BeforeEach
    void donnees() {
        email = "entreprise-" + UUID.randomUUID() + "@example.invalid";
        admin = "gestionnaire-" + UUID.randomUUID() + "@example.invalid";
        var e =
                new Entreprise(
                        email,
                        "hash-test",
                        LocalDateTime.now(),
                        "Entreprise test",
                        "TVA-" + UUID.randomUUID(),
                        "IT");
        entrepriseId = entreprises.saveAndFlush(e).getId();
        Gestionnaire g = new Gestionnaire();
        g.setEmail(admin);
        g.setMotDePasse("hash-test");
        g.setDateInscription(LocalDateTime.now());
        gestionnaires.saveAndFlush(g);
        competenceId =
                competences.saveAndFlush(new Competence("Test-" + UUID.randomUUID())).getId();
    }

    Offre creer() {
        return offres.creer(
                new Offre(
                        "Mission test",
                        "Description",
                        "Bruxelles",
                        10,
                        BigDecimal.valueOf(500),
                        null),
                Set.of(competenceId),
                email);
    }

    @Test
    void brouillonSoumissionPublicationPuisCatalogue() {
        var o = creer();
        assertEquals(StatutOffre.BROUILLON, o.getStatut());
        assertEquals(entrepriseId, o.getEntreprise().getId());
        offres.soumettre(o.getId(), email);
        validation.valider(o.getId(), admin);
        var dto = mapper.toResponse(offres.consulterPubliee(o.getId()));
        assertEquals(StatutOffre.PUBLIEE, dto.statut());
        assertEquals(
                List.of(competenceId),
                dto.competences().stream().map(CompetenceResponse::id).toList());
        assertTrue(offres.rechercherPubliees().stream().anyMatch(x -> x.getId().equals(o.getId())));
    }

    @Test
    void entrepriseEtrangereNeSoumetPasUneOffre() {
        var o = creer();
        var autre =
                entreprises.saveAndFlush(
                        new Entreprise(
                                "autre-" + UUID.randomUUID() + "@example.invalid",
                                "hash",
                                LocalDateTime.now(),
                                "Autre",
                                "TVA-" + UUID.randomUUID(),
                                "IT"));
        assertThrows(
                AccesInterditException.class, () -> offres.soumettre(o.getId(), autre.getEmail()));
        assertEquals(StatutOffre.BROUILLON, o.getStatut());
    }

    @Test
    void competencesInexistantesNeCreentAucuneOffre() {
        long avant = offreRepo.count();
        assertThrows(
                RessourceIntrouvableException.class,
                () ->
                        offres.creer(
                                new Offre("Test", "Description", "Ville", 1, BigDecimal.TEN, null),
                                Set.of(Long.MAX_VALUE),
                                email));
        assertEquals(avant, offreRepo.count());
    }

    @Test
    void offreBrouillonInvisibleAuCatalogue() {
        var o = creer();
        assertThrows(RessourceIntrouvableException.class, () -> offres.consulterPubliee(o.getId()));
    }
}
