package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.security.interfaces.RSAPrivateKey;
import java.time.*;
import java.util.Date;

@SpringBootTest
@AutoConfigureMockMvc
@Import(Pfd79ApiTest.Tokens.class)
class RecetteSprint3ApiTest {
    static final String JSON = "application/json";

    @Autowired MockMvc mvc;
    @Autowired ConsultantRepository consultants;
    @Autowired EntrepriseRepository entreprises;
    @Autowired GestionnaireRepository gestionnaires;
    @Autowired OffreRepository offres;
    @Autowired CandidatureRepository candidatures;
    @Autowired CompetenceRepository competences;

    Consultant consultant;
    Entreprise entreprise, autreEntreprise;
    Gestionnaire gestionnaire;
    Offre offre;

    @BeforeEach
    void donnees() {
        nettoyer();
        entreprise =
                entreprise(
                        "entreprise.recette@example.invalid", "Entreprise Démo", "TVA-RECETTE-1");
        autreEntreprise =
                entreprise("autre.recette@example.invalid", "Autre Démo", "TVA-RECETTE-2");
        gestionnaire = new Gestionnaire();
        commun(gestionnaire, "gestion.recette@example.invalid");
        gestionnaire = gestionnaires.saveAndFlush(gestionnaire);
        consultant = new Consultant();
        commun(consultant, "alex.dupont.recette@example.invalid");
        consultant.setNom("Dupont");
        consultant.setPrenom("Alex");
        consultant.setTjm(new BigDecimal("500.00"));
        consultant.setDisponibleLe(LocalDate.of(2027, 1, 4));
        consultant = consultants.saveAndFlush(consultant);
        offre =
                new Offre(
                        "Mission Java fictive",
                        "Mission de recette",
                        "Bruxelles",
                        20,
                        new BigDecimal("600.00"),
                        entreprise);
        offre.soumettre();
        offre = offres.saveAndFlush(offre);
    }

    @AfterEach
    void nettoyer() {
        candidatures.deleteAll();
        offres.deleteAll();
        consultants.deleteAll();
        entreprises.deleteAll();
        gestionnaires.deleteAll();
        competences.deleteAll();
    }

    Entreprise entreprise(String email, String nom, String tva) {
        var e = new Entreprise();
        commun(e, email);
        e.setNom(nom);
        e.setNumeroTva(tva);
        e.setSecteur("IT");
        return entreprises.saveAndFlush(e);
    }

    void commun(Utilisateur user, String email) {
        user.setEmail(email);
        user.setMotDePasse("HASH_FICTIF_NON_UTILISABLE");
        user.setDateInscription(LocalDateTime.now());
    }

    void publierOffre() {
        offre.publier();
        offre = offres.saveAndFlush(offre);
    }

    Candidature candidatureEnBase(StatutCandidature statut) {
        var c = new Candidature();
        c.setOffre(offre);
        c.setConsultant(consultant);
        c.setMessage("Motivation de recette");
        c.setDateCandidature(LocalDateTime.now());
        c.setStatut(statut);
        return candidatures.saveAndFlush(c);
    }

    StatutCandidature statutEnBase(Long id) {
        return candidatures.findById(id).orElseThrow().getStatut();
    }

    String bearer(String subject) throws Exception {
        var claims =
                new JWTClaimsSet.Builder()
                        .subject(subject)
                        .issuer(Pfd79ApiTest.ISSUER)
                        .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                        .issueTime(new Date())
                        .build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) Pfd79ApiTest.KEYS.getPrivate()));
        return "Bearer " + jwt.serialize();
    }

    ResultActions valider(String email) throws Exception {
        return mvc.perform(
                post("/api/offres/{id}/validation", offre.getId())
                        .header("Authorization", bearer(email)));
    }

    ResultActions postuler(String email) throws Exception {
        return mvc.perform(
                post("/api/offres/{id}/candidatures", offre.getId())
                        .header("Authorization", bearer(email))
                        .contentType(JSON)
                        .content(
                                "{\"message\":\"Disponible en janvier, expérience Spring"
                                    + " Boot.\"}"));
    }

    ResultActions decider(Long candidatureId, String email, String statut) throws Exception {
        return mvc.perform(
                patch("/api/candidatures/{id}/statut", candidatureId)
                        .header("Authorization", bearer(email))
                        .contentType(JSON)
                        .content("{\"statut\":\"" + statut + "\"}"));
    }

    @Test
    void parcoursCompletDeLaValidationALaRetenue() throws Exception {
        // Les étapes création/soumission passent maintenant par les contrôleurs PFD-80.
        offres.deleteById(offre.getId());
        var java = competences.saveAndFlush(new Competence("Java recette"));
        String cree =
                mvc.perform(
                                post("/api/offres")
                                        .header("Authorization", bearer(entreprise.getEmail()))
                                        .contentType(JSON)
                                        .content(
                                                """
                                                {"titre":"Mission Java fictive","description":"Mission de recette","lieu":"Bruxelles",
                                                 "dureeJours":20,"tjmMax":600.00,"competenceIds":[%d]}
                                                """
                                                        .formatted(java.getId())))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.statut").value("BROUILLON"))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        Long offreId = ((Number) JsonPath.read(cree, "$.id")).longValue();
        offre = offres.findById(offreId).orElseThrow();
        mvc.perform(
                        post("/api/offres/{id}/soumission", offreId)
                                .header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_VALIDATION"));
        valider(gestionnaire.getEmail())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PUBLIEE"))
                .andExpect(jsonPath("$.gestionnaireId").value(gestionnaire.getId().intValue()));
        assertEquals(StatutOffre.PUBLIEE, offres.findById(offre.getId()).orElseThrow().getStatut());

        String reponse =
                postuler(consultant.getEmail())
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.statut").value("RECUE"))
                        .andExpect(jsonPath("$.offreId").value(offre.getId().intValue()))
                        .andExpect(jsonPath("$.consultantId").value(consultant.getId().intValue()))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        Number numero = JsonPath.read(reponse, "$.id");
        Long candidatureId = numero.longValue();

        mvc.perform(get("/api/candidatures").header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(candidatureId.intValue()))
                .andExpect(jsonPath("$[0].statut").value("RECUE"));

        decider(candidatureId, entreprise.getEmail(), "PRESELECTIONNEE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PRESELECTIONNEE"));
        decider(candidatureId, entreprise.getEmail(), "RETENUE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("RETENUE"));

        var enBase = candidatures.findByOffreId(offre.getId());
        assertEquals(1, enBase.size());
        assertEquals(candidatureId, enBase.get(0).getId());
        assertEquals(StatutCandidature.RETENUE, enBase.get(0).getStatut());
        assertEquals(consultant.getId(), enBase.get(0).getConsultant().getId());
        assertEquals(
                gestionnaire.getId(),
                offres.findById(offre.getId()).orElseThrow().getGestionnaire().getId());
    }

    @Test
    void sansJetonChaqueActionRetourne401() throws Exception {
        mvc.perform(post("/api/offres/{id}/validation", offre.getId()))
                .andExpect(status().isUnauthorized());
        mvc.perform(
                        post("/api/offres/{id}/candidatures", offre.getId())
                                .contentType(JSON)
                                .content("{\"message\":\"Motivation\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/candidatures")).andExpect(status().isUnauthorized());
        mvc.perform(
                        patch("/api/candidatures/1/statut")
                                .contentType(JSON)
                                .content("{\"statut\":\"PRESELECTIONNEE\"}"))
                .andExpect(status().isUnauthorized());
        assertEquals(
                StatutOffre.EN_VALIDATION,
                offres.findById(offre.getId()).orElseThrow().getStatut());
        assertEquals(0, candidatures.count());
    }

    @Test
    void uneAutreEntrepriseNePeutPasDecider() throws Exception {
        publierOffre();
        var candidature = candidatureEnBase(StatutCandidature.RECUE);
        decider(candidature.getId(), autreEntreprise.getEmail(), "PRESELECTIONNEE")
                .andExpect(status().isForbidden());
        assertEquals(StatutCandidature.RECUE, statutEnBase(candidature.getId()));
    }

    @Test
    void uneEntrepriseNePeutPasValiderUneOffre() throws Exception {
        valider(entreprise.getEmail()).andExpect(status().isForbidden());
        assertEquals(
                StatutOffre.EN_VALIDATION,
                offres.findById(offre.getId()).orElseThrow().getStatut());
    }

    @Test
    void uneCandidatureEnDoublonRetourne409() throws Exception {
        publierOffre();
        postuler(consultant.getEmail()).andExpect(status().isCreated());
        postuler(consultant.getEmail()).andExpect(status().isConflict());
        assertEquals(1, candidatures.findByOffreId(offre.getId()).size());
    }

    @Test
    void lePassageDirectDeRecueARetenueRetourne409() throws Exception {
        publierOffre();
        var candidature = candidatureEnBase(StatutCandidature.RECUE);
        decider(candidature.getId(), entreprise.getEmail(), "RETENUE")
                .andExpect(status().isConflict());
        assertEquals(StatutCandidature.RECUE, statutEnBase(candidature.getId()));
    }

    @Test
    void uneCandidatureDejaRetenueNeChangePlusDeStatut() throws Exception {
        publierOffre();
        var candidature = candidatureEnBase(StatutCandidature.RETENUE);
        decider(candidature.getId(), entreprise.getEmail(), "REFUSEE")
                .andExpect(status().isConflict());
        assertEquals(StatutCandidature.RETENUE, statutEnBase(candidature.getId()));
    }
}
