package be.profacile.missionfacile;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.security.*;
import java.security.interfaces.*;
import java.time.*;
import java.util.*;

/**
 * Offres et compétences : vrais filtres HTTP, JWT signés, services et repositories réels, base H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(OffreApiTest.Tokens.class)
class OffreApiTest {
    static final KeyPair KEYS = keys();
    static final String ISSUER = "https://issuer.example.invalid";
    @Autowired MockMvc mvc;
    @Autowired OffreRepository offres;
    @Autowired CompetenceRepository competences;
    @Autowired EntrepriseRepository entreprises;
    @Autowired GestionnaireRepository gestionnaires;
    Entreprise entreprise, autre;
    Gestionnaire gestionnaire;
    Competence java, spring;

    static KeyPair keys() {
        try {
            var generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Tokens {
        @Bean
        JwtDecoder jwtDecoder() {
            var decoder =
                    NimbusJwtDecoder.withPublicKey((RSAPublicKey) KEYS.getPublic())
                            .signatureAlgorithm(SignatureAlgorithm.RS256)
                            .build();
            decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
            return decoder;
        }
    }

    @BeforeEach
    void donnees() {
        offres.deleteAll();
        competences.deleteAll();
        entreprises.deleteAll();
        gestionnaires.deleteAll();
        entreprise =
                entreprises.saveAndFlush(
                        new Entreprise(
                                "entreprise@example.invalid",
                                "HASH_FICTIF_NON_UTILISABLE",
                                LocalDateTime.now(),
                                "Entreprise fictive",
                                "TVA-FICTIVE-1",
                                "IT"));
        autre =
                entreprises.saveAndFlush(
                        new Entreprise(
                                "autre@example.invalid",
                                "HASH_FICTIF_NON_UTILISABLE",
                                LocalDateTime.now(),
                                "Autre entreprise",
                                "TVA-FICTIVE-2",
                                "IT"));
        gestionnaire =
                gestionnaires.saveAndFlush(
                        new Gestionnaire(
                                "gestion@example.invalid",
                                "HASH_FICTIF_NON_UTILISABLE",
                                LocalDateTime.now()));
        java = competences.saveAndFlush(new Competence("Java"));
        spring = competences.saveAndFlush(new Competence("Spring"));
    }

    String bearer(String subject) throws Exception {
        return bearer(subject, ISSUER, Instant.now().plusSeconds(300), KEYS);
    }

    String bearer(String subject, String issuer, Instant expiration, KeyPair keys)
            throws Exception {
        var claims =
                new JWTClaimsSet.Builder()
                        .subject(subject)
                        .issuer(issuer)
                        .expirationTime(Date.from(expiration))
                        .issueTime(new Date())
                        .build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) keys.getPrivate()));
        return "Bearer " + jwt.serialize();
    }

    String corps(String duree, String tjm, String competencesJson) {
        return """
        {"titre":"Mission Java","description":"Backend Spring","lieu":"Bruxelles",
         "dureeJours":%s,"tjmMax":%s,"competenceIds":%s}\
        """
                .formatted(duree, tjm, competencesJson);
    }

    String corpsValide() {
        return corps("20", "600.00", "[" + java.getId() + "]");
    }

    Offre offre(Entreprise proprietaire, boolean publiee) {
        var offre =
                new Offre(
                        "Offre " + (publiee ? "publiée" : "brouillon"),
                        "Description",
                        "Bruxelles",
                        10,
                        BigDecimal.TEN,
                        proprietaire);
        offre.setCompetences(new HashSet<>(Set.of(java)));
        if (publiee) {
            offre.soumettre();
            offre.publier();
        }
        return offres.saveAndFlush(offre);
    }

    // ---------- POST /api/offres ----------

    @Test
    void creationBrouillonParLEntrepriseConnectee() throws Exception {
        mvc.perform(
                        post("/api/offres")
                                .header("Authorization", bearer(entreprise.getEmail()))
                                .contentType("application/json")
                                .content(corpsValide()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/offres/")))
                .andExpect(jsonPath("$.statut").value("BROUILLON"))
                .andExpect(jsonPath("$.entrepriseId").value(entreprise.getId().intValue()))
                .andExpect(jsonPath("$.competences[0].libelle").value("Java"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist());
        Offre enregistree = offres.findByEntrepriseId(entreprise.getId()).getFirst();
        assertEquals(StatutOffre.BROUILLON, enregistree.getStatut());
        assertNull(offres.findById(enregistree.getId()).orElseThrow().getGestionnaire());
    }

    @Test
    void entreesInvalidesRetournent400SansRienEnregistrer() throws Exception {
        String idJava = "[" + java.getId() + "]";
        for (String body :
                new String[] {
                    corps("0", "600", idJava), // durée non positive
                    corps("-5", "600", idJava),
                    corps("20", "-1", idJava), // TJM négatif
                    corps("20", "600", "[]"), // aucune compétence
                    "{\"titre\":\"  "
                        + " \",\"description\":\"D\",\"lieu\":\"L\",\"dureeJours\":5,\"tjmMax\":1,\"competenceIds\":"
                            + idJava
                            + "}",
                    corpsValide()
                            .replace(
                                    "{", "{\"statut\":\"PUBLIEE\","), // statut imposé par le client
                    corpsValide()
                            .replace(
                                    "{",
                                    "{\"entrepriseId\":"
                                            + autre.getId()
                                            + ","), // propriétaire imposé par le client
                    corpsValide().replace("{", "{\"gestionnaireId\":" + gestionnaire.getId() + ","),
                    "{\"titre\":"
                }) {
            mvc.perform(
                            post("/api/offres")
                                    .header("Authorization", bearer(entreprise.getEmail()))
                                    .contentType("application/json")
                                    .content(body))
                    .andExpect(status().isBadRequest());
        }
        assertEquals(0, offres.count());
    }

    @Test
    void creationSansJetonOuJetonInvalideRetourne401() throws Exception {
        mvc.perform(post("/api/offres").contentType("application/json").content(corpsValide()))
                .andExpect(status().isUnauthorized());
        for (String token :
                new String[] {
                    "Bearer faux",
                    bearer(entreprise.getEmail(), ISSUER, Instant.now().minusSeconds(120), KEYS),
                    bearer(entreprise.getEmail(), ISSUER, Instant.now().plusSeconds(300), keys())
                }) {
            mvc.perform(
                            post("/api/offres")
                                    .header("Authorization", token)
                                    .contentType("application/json")
                                    .content(corpsValide()))
                    .andExpect(status().isUnauthorized());
        }
        assertEquals(0, offres.count());
    }

    @Test
    void unGestionnaireOuUnCompteInconnuNePeutPasCreer() throws Exception {
        for (String sujet : new String[] {gestionnaire.getEmail(), "absent@example.invalid"}) {
            mvc.perform(
                            post("/api/offres")
                                    .header("Authorization", bearer(sujet))
                                    .contentType("application/json")
                                    .content(corpsValide()))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        }
        assertEquals(0, offres.count());
    }

    // ---------- POST /api/offres/{id}/soumission ----------

    @Test
    void soumissionPuisSecondeSoumissionRefusee() throws Exception {
        Offre brouillon = offre(entreprise, false);
        mvc.perform(
                        post("/api/offres/{id}/soumission", brouillon.getId())
                                .header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_VALIDATION"));
        assertEquals(
                StatutOffre.EN_VALIDATION,
                offres.findById(brouillon.getId()).orElseThrow().getStatut());
        mvc.perform(
                        post("/api/offres/{id}/soumission", brouillon.getId())
                                .header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void uneAutreEntrepriseNePeutPasSoumettre() throws Exception {
        Offre brouillon = offre(entreprise, false);
        mvc.perform(
                        post("/api/offres/{id}/soumission", brouillon.getId())
                                .header("Authorization", bearer(autre.getEmail())))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/offres/{id}/soumission", brouillon.getId())
                                .header("Authorization", bearer(gestionnaire.getEmail())))
                .andExpect(status().isForbidden());
        assertEquals(
                StatutOffre.BROUILLON,
                offres.findById(brouillon.getId()).orElseThrow().getStatut());
    }

    @Test
    void soumissionDUneOffreAbsenteOuSansJeton() throws Exception {
        mvc.perform(
                        post("/api/offres/999999/soumission")
                                .header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isNotFound());
        mvc.perform(
                        post("/api/offres/abc/soumission")
                                .header("Authorization", bearer(entreprise.getEmail())))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/offres/1/soumission")).andExpect(status().isUnauthorized());
    }

    // ---------- GET /api/offres et /api/offres/{id} ----------

    @Test
    void leCataloguePublicNeContientQueLesOffresPubliees() throws Exception {
        Offre publiee = offre(entreprise, true);
        offre(entreprise, false);
        Offre enValidation = offre(autre, false);
        enValidation.soumettre();
        offres.saveAndFlush(enValidation);
        mvc.perform(get("/api/offres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(publiee.getId().intValue()))
                .andExpect(jsonPath("$[0].statut").value("PUBLIEE"));
    }

    @Test
    void detailPublicUniquementPourUneOffrePubliee() throws Exception {
        Offre publiee = offre(entreprise, true);
        Offre brouillon = offre(entreprise, false);
        mvc.perform(get("/api/offres/{id}", publiee.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Offre publiée"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
        mvc.perform(get("/api/offres/{id}", brouillon.getId())).andExpect(status().isNotFound());
        mvc.perform(get("/api/offres/999999")).andExpect(status().isNotFound());
    }

    // ---------- GET /api/competences ----------

    @Test
    void leReferentielDesCompetencesEstTrie() throws Exception {
        mvc.perform(get("/api/competences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].libelle").value("Java"))
                .andExpect(jsonPath("$[1].libelle").value("Spring"));
        mvc.perform(get("/api/competences").param("libelle", "  JAVA "))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].libelle").value("Java"));
        mvc.perform(get("/api/competences").param("libelle", "Cobol"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void competenceInexistanteRetourne404SansCreerOffre() throws Exception {
        mvc.perform(
                        post("/api/offres")
                                .header("Authorization", bearer(entreprise.getEmail()))
                                .contentType("application/json")
                                .content(corps("20", "600", "[999999]")))
                .andExpect(status().isNotFound());
        assertEquals(0, offres.count());
    }
}
