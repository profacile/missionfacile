package be.profacile.missionfacile;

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
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Vrais filtres HTTP, vrais JWT signés, services et repositories réels, base H2. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(Pfd79ApiTest.Tokens.class)
class Pfd79ApiTest {
    static final KeyPair KEYS = keys();
    static final String ISSUER = "https://issuer.example.invalid";
    @Autowired MockMvc mvc;
    @Autowired EntrepriseRepository entreprises;
    @Autowired GestionnaireRepository gestionnaires;
    @Autowired OffreRepository offres;
    Entreprise entreprise, autre;
    Gestionnaire gestionnaire;
    Offre offre;

    static KeyPair keys() {
        try { var generator = KeyPairGenerator.getInstance("RSA"); generator.initialize(2048); return generator.generateKeyPair(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    @TestConfiguration(proxyBeanMethods = false)
    static class Tokens {
        @Bean JwtDecoder jwtDecoder() {
            var decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) KEYS.getPublic()).signatureAlgorithm(SignatureAlgorithm.RS256).build();
            decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
            return decoder;
        }
    }
    @BeforeEach void donnees() {
        offres.deleteAll(); entreprises.deleteAll(); gestionnaires.deleteAll();
        entreprise = entreprise("entreprise@example.invalid", "TVA-1");
        autre = entreprise("autre@example.invalid", "TVA-2");
        gestionnaire = new Gestionnaire(); commun(gestionnaire, "gestion@example.invalid"); gestionnaire = gestionnaires.saveAndFlush(gestionnaire);
        offre = new Offre("Mission Java", "Description", "Bruxelles", 10, BigDecimal.TEN, entreprise);
        offre.soumettre(); offre = offres.saveAndFlush(offre);
    }
    Entreprise entreprise(String email, String tva) {
        var e = new Entreprise(); commun(e, email); e.setNom("Entreprise fictive"); e.setNumeroTva(tva); e.setSecteur("IT");
        return entreprises.saveAndFlush(e);
    }
    void commun(Utilisateur user, String email) {
        user.setEmail(email); user.setMotDePasse("HASH_FICTIF_NON_UTILISABLE"); user.setDateInscription(LocalDateTime.now());
    }
    String bearer(String subject) throws Exception { return bearer(subject, ISSUER, Instant.now().plusSeconds(300), KEYS); }
    String bearer(String subject, String issuer, Instant expiration, KeyPair keys) throws Exception {
        var claims = new JWTClaimsSet.Builder().subject(subject).issuer(issuer).expirationTime(Date.from(expiration)).issueTime(new Date()).build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) keys.getPrivate())); return "Bearer " + jwt.serialize();
    }
    @Test void consulterNeRetourneAucunSecret() throws Exception {
        mvc.perform(get("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(entreprise.getEmail())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Entreprise fictive"))
            .andExpect(jsonPath("$.motDePasse").doesNotExist()).andExpect(jsonPath("$.email").doesNotExist());
    }
    @Test void patchPartielEstPersisteSansEffacerLesAutresChamps() throws Exception {
        mvc.perform(patch("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"nom\":\"Nouveau nom\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numeroTva").value("TVA-1"));
        assertEquals("Nouveau nom", entreprises.findById(entreprise.getId()).orElseThrow().getNom());
    }
    @Test void champBlancEtChampInconnuSontRefuses() throws Exception {
        for (String body : new String[]{"{\"nom\":\"   \"}", "{\"id\":123}", "{\"role\":\"GESTIONNAIRE\"}", "{\"nom\":"}) {
            mvc.perform(patch("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(entreprise.getEmail()))
                .contentType("application/json").content(body)).andExpect(status().isBadRequest());
        }
    }
    @Test void unDoublonTvaRetourne409() throws Exception {
        mvc.perform(patch("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"numeroTva\":\"TVA-2\"}"))
            .andExpect(status().isConflict()).andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        assertEquals("TVA-1", entreprises.findById(entreprise.getId()).orElseThrow().getNumeroTva());
    }
    @Test void uneAutreEntrepriseNePeutNiLireNiModifier() throws Exception {
        mvc.perform(get("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(autre.getEmail())))
            .andExpect(status().isForbidden());
        mvc.perform(patch("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer(autre.getEmail()))
            .contentType("application/json").content("{\"nom\":\"Intrusion\"}"))
            .andExpect(status().isForbidden());
        assertEquals("Entreprise fictive", entreprises.findById(entreprise.getId()).orElseThrow().getNom());
    }
    @Test void sansJetonOuAvecJetonInvalideRetourne401() throws Exception {
        mvc.perform(get("/api/entreprises/{id}", entreprise.getId())).andExpect(status().isUnauthorized());
        for (String token : new String[]{"Bearer faux", bearer(entreprise.getEmail(), ISSUER, Instant.now().minusSeconds(120), KEYS),
            bearer(entreprise.getEmail(), "https://mauvais.example.invalid", Instant.now().plusSeconds(300), KEYS),
            bearer(entreprise.getEmail(), ISSUER, Instant.now().plusSeconds(300), keys())}) {
            mvc.perform(get("/api/entreprises/{id}", entreprise.getId()).header("Authorization", token)).andExpect(status().isUnauthorized());
        }
    }
    @Test void unJetonValideSansCompteEntrepriseEstRefuse() throws Exception {
        mvc.perform(get("/api/entreprises/{id}", entreprise.getId()).header("Authorization", bearer("absent@example.invalid")))
            .andExpect(status().isForbidden());
    }
    @Test void publicationParGestionnairePuisSecondeValidationRefusee() throws Exception {
        mvc.perform(post("/api/offres/{id}/validation", offre.getId()).header("Authorization", bearer(gestionnaire.getEmail())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("PUBLIEE"))
            .andExpect(jsonPath("$.gestionnaireId").value(gestionnaire.getId().intValue()));
        assertEquals(StatutOffre.PUBLIEE, offres.findById(offre.getId()).orElseThrow().getStatut());
        mvc.perform(post("/api/offres/{id}/validation", offre.getId()).header("Authorization", bearer(gestionnaire.getEmail())))
            .andExpect(status().isConflict());
    }
    @Test void entrepriseNePeutPasValiderUneOffre() throws Exception {
        mvc.perform(post("/api/offres/{id}/validation", offre.getId()).header("Authorization", bearer(entreprise.getEmail())))
            .andExpect(status().isForbidden());
        assertEquals(StatutOffre.EN_VALIDATION, offres.findById(offre.getId()).orElseThrow().getStatut());
    }
    @Test void offreAbsenteEtIdentifiantMalforme() throws Exception {
        mvc.perform(post("/api/offres/999999/validation").header("Authorization", bearer(gestionnaire.getEmail())))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/entreprises/abc").header("Authorization", bearer(entreprise.getEmail())))
            .andExpect(status().isBadRequest());
    }
}
