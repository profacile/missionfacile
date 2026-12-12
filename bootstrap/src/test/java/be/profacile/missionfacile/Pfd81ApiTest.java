package be.profacile.missionfacile;

import be.profacile.missionfacile.domain.model.*;
import be.profacile.missionfacile.domain.repository.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.security.interfaces.RSAPrivateKey;
import java.time.*;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(Pfd79ApiTest.Tokens.class)
class Pfd81ApiTest {
    @Autowired MockMvc mvc;
    @Autowired ConsultantRepository consultants;
    @Autowired EntrepriseRepository entreprises;
    @Autowired GestionnaireRepository gestionnaires;
    @Autowired OffreRepository offres;
    @Autowired CandidatureRepository candidatures;
    @Autowired CompetenceRepository competences;

    Consultant consultant, autreConsultant;
    Entreprise entreprise, autreEntreprise;
    Gestionnaire gestionnaire;
    Competence java;
    Offre offrePubliee, offreBrouillon;
    Candidature candidature;

    @BeforeEach void donnees() {
        nettoyer();
        java = competences.saveAndFlush(new Competence("Java-PFD81"));
        entreprise = entreprise("entreprise.pfd81@example.invalid", "TVA-PFD81-1");
        autreEntreprise = entreprise("autre-entreprise.pfd81@example.invalid", "TVA-PFD81-2");
        gestionnaire = new Gestionnaire(); commun(gestionnaire, "gestionnaire.pfd81@example.invalid"); gestionnaire = gestionnaires.saveAndFlush(gestionnaire);
        consultant = consultant("consultant.pfd81@example.invalid");
        autreConsultant = consultant("autre-consultant.pfd81@example.invalid");
        offrePubliee = offre(entreprise, "Mission publiée PFD81");
        offrePubliee.soumettre(); offrePubliee.publier(); offrePubliee = offres.saveAndFlush(offrePubliee);
        offreBrouillon = offre(entreprise, "Mission brouillon PFD81");
        offreBrouillon = offres.saveAndFlush(offreBrouillon);
        candidature = new Candidature();
        candidature.setOffre(offrePubliee); candidature.setConsultant(consultant);
        candidature.setMessage("Motivation initiale"); candidature.setDateCandidature(LocalDateTime.now()); candidature.setStatut(StatutCandidature.RECUE);
        candidature = candidatures.saveAndFlush(candidature);
    }

    @AfterEach void nettoyer() {
        candidatures.deleteAll();
        offres.deleteAll();
        consultants.deleteAll();
        entreprises.deleteAll();
        gestionnaires.deleteAll();
        competences.deleteAll();
    }

    Entreprise entreprise(String email, String tva) {
        var e = new Entreprise(); commun(e, email); e.setNom("Entreprise fictive PFD81"); e.setNumeroTva(tva); e.setSecteur("IT");
        return entreprises.saveAndFlush(e);
    }
    Consultant consultant(String email) {
        var c = new Consultant(); commun(c, email); c.setNom("Nom fictif"); c.setPrenom("Prenom fictif");
        c.setTjm(new BigDecimal("500.00")); c.setDisponibleLe(LocalDate.now().plusDays(10));
        c.getCompetences().add(java);
        return consultants.saveAndFlush(c);
    }
    Offre offre(Entreprise proprietaire, String titre) {
        return new Offre(titre, "Description fictive", "Bruxelles", 10, new BigDecimal("600.00"), proprietaire);
    }
    void commun(Utilisateur user, String email) {
        user.setEmail(email); user.setMotDePasse("HASH_FICTIF_NON_UTILISABLE"); user.setDateInscription(LocalDateTime.now());
    }
    String bearer(String subject) throws Exception {
        var claims = new JWTClaimsSet.Builder().subject(subject).issuer(Pfd79ApiTest.ISSUER)
            .expirationTime(Date.from(Instant.now().plusSeconds(300))).issueTime(new Date()).build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner((RSAPrivateKey) Pfd79ApiTest.KEYS.getPrivate()));
        return "Bearer " + jwt.serialize();
    }

    @Test void consulterSonProfilNeRetourneAucunMotDePasse() throws Exception {
        mvc.perform(get("/api/consultants/me").header("Authorization", bearer(consultant.getEmail())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nom").value("Nom fictif"))
            .andExpect(jsonPath("$.competences[0]").value("Java-PFD81"))
            .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }
    @Test void uneEntrepriseNePeutPasConsulterUnProfilConsultant() throws Exception {
        mvc.perform(get("/api/consultants/me").header("Authorization", bearer(entreprise.getEmail())))
            .andExpect(status().isForbidden());
    }

    @Test void patchPartielEstPersisteSansEffacerLesAutresChamps() throws Exception {
        mvc.perform(patch("/api/consultants/me").header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"tjm\":650.00}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.prenom").value("Prenom fictif"));
        assertEquals(new BigDecimal("650.00"), consultants.findById(consultant.getId()).orElseThrow().getTjm());
    }
    @Test void unTjmNegatifEstRefuse() throws Exception {
        mvc.perform(patch("/api/consultants/me").header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"tjm\":-1}"))
            .andExpect(status().isBadRequest());
        assertEquals(new BigDecimal("500.00"), consultants.findById(consultant.getId()).orElseThrow().getTjm());
    }
    @Test void uneEntrepriseNePeutPasModifierUnProfilConsultant() throws Exception {
        mvc.perform(patch("/api/consultants/me").header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"tjm\":650.00}"))
            .andExpect(status().isForbidden());
    }
    @Test void uneCompetenceInconnueEstRefusee() throws Exception {
        mvc.perform(patch("/api/consultants/me").header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"competenceIds\":[999999]}"))
            .andExpect(status().isNotFound());
    }

    @Test void postulerSurUneOffrePublieeCreeUneCandidatureRecue() throws Exception {
        mvc.perform(post("/api/offres/{id}/candidatures", offrePubliee.getId()).header("Authorization", bearer(autreConsultant.getEmail()))
            .contentType("application/json").content("{\"message\":\"Disponible immédiatement\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.statut").value("RECUE"))
            .andExpect(jsonPath("$.consultantId").value(autreConsultant.getId().intValue()));
    }
    @Test void unMessageBlancEstRefuse() throws Exception {
        mvc.perform(post("/api/offres/{id}/candidatures", offrePubliee.getId()).header("Authorization", bearer(autreConsultant.getEmail()))
            .contentType("application/json").content("{\"message\":\"   \"}"))
            .andExpect(status().isBadRequest());
    }
    @Test void uneEntrepriseNePeutPasPostuler() throws Exception {
        mvc.perform(post("/api/offres/{id}/candidatures", offrePubliee.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"message\":\"Motivation\"}"))
            .andExpect(status().isForbidden());
    }
    @Test void uneOffreInconnueRetourne404() throws Exception {
        mvc.perform(post("/api/offres/999999/candidatures").header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"message\":\"Motivation\"}"))
            .andExpect(status().isNotFound());
    }
    @Test void uneOffreEnBrouillonRefuseLaCandidature() throws Exception {
        mvc.perform(post("/api/offres/{id}/candidatures", offreBrouillon.getId()).header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"message\":\"Motivation\"}"))
            .andExpect(status().isConflict());
    }
    @Test void uneCandidatureEnDoublonEstRefusee() throws Exception {
        mvc.perform(post("/api/offres/{id}/candidatures", offrePubliee.getId()).header("Authorization", bearer(consultant.getEmail()))
            .contentType("application/json").content("{\"message\":\"Nouvelle tentative\"}"))
            .andExpect(status().isConflict());
    }

    @Test void unConsultantNeVoitQueSesPropresCandidatures() throws Exception {
        mvc.perform(get("/api/candidatures").header("Authorization", bearer(consultant.getEmail())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(candidature.getId().intValue()));
    }
    @Test void uneEntrepriseVoitLesCandidaturesDeSesOffres() throws Exception {
        mvc.perform(get("/api/candidatures").header("Authorization", bearer(entreprise.getEmail())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(candidature.getId().intValue()));
    }
    @Test void unGestionnaireNePeutPasLireLesCandidatures() throws Exception {
        mvc.perform(get("/api/candidatures").header("Authorization", bearer(gestionnaire.getEmail())))
            .andExpect(status().isForbidden());
    }

    @Test void uneEntrepriseFaitPasserSaCandidatureAPreselectionnee() throws Exception {
        mvc.perform(patch("/api/candidatures/{id}/statut", candidature.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"statut\":\"PRESELECTIONNEE\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("PRESELECTIONNEE"));
        assertEquals(StatutCandidature.PRESELECTIONNEE, candidatures.findById(candidature.getId()).orElseThrow().getStatut());
    }
    @Test void unStatutAbsentEstRefuse() throws Exception {
        mvc.perform(patch("/api/candidatures/{id}/statut", candidature.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest());
    }
    @Test void uneAutreEntrepriseNePeutPasDecider() throws Exception {
        mvc.perform(patch("/api/candidatures/{id}/statut", candidature.getId()).header("Authorization", bearer(autreEntreprise.getEmail()))
            .contentType("application/json").content("{\"statut\":\"PRESELECTIONNEE\"}"))
            .andExpect(status().isForbidden());
        assertEquals(StatutCandidature.RECUE, candidatures.findById(candidature.getId()).orElseThrow().getStatut());
    }
    @Test void uneCandidatureInconnueRetourne404() throws Exception {
        mvc.perform(patch("/api/candidatures/999999/statut").header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"statut\":\"PRESELECTIONNEE\"}"))
            .andExpect(status().isNotFound());
    }
    @Test void uneTransitionInterditeEstRefusee() throws Exception {
        mvc.perform(patch("/api/candidatures/{id}/statut", candidature.getId()).header("Authorization", bearer(entreprise.getEmail()))
            .contentType("application/json").content("{\"statut\":\"RETENUE\"}"))
            .andExpect(status().isConflict());
        assertEquals(StatutCandidature.RECUE, candidatures.findById(candidature.getId()).orElseThrow().getStatut());
    }

    @Test void sansJetonChaqueEndpointRetourne401() throws Exception {
        mvc.perform(get("/api/consultants/me")).andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/consultants/me").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/offres/{id}/candidatures", offrePubliee.getId()).contentType("application/json").content("{\"message\":\"Motivation\"}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/candidatures")).andExpect(status().isUnauthorized());
        mvc.perform(patch("/api/candidatures/{id}/statut", candidature.getId()).contentType("application/json").content("{\"statut\":\"PRESELECTIONNEE\"}")).andExpect(status().isUnauthorized());
    }
}
