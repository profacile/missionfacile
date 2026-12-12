package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.missionfacile.domain.model.StatutCandidature;
import be.profacile.missionfacile.domain.model.StatutOffre;
import be.profacile.missionfacile.domain.repository.CandidatureRepository;
import be.profacile.missionfacile.domain.repository.OffreRepository;
import be.profacile.missionfacile.domain.repository.UtilisateurRepository;
import be.profacile.missionfacile.domain.service.InitialisationLocaleService;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/** Vraie connexion et vrais JWT, schéma migré Flyway et comptes locaux, aucun @MockBean JWT. */
@SpringBootTest(
        properties = {
            "spring.flyway.enabled=true",
            "spring.jpa.hibernate.ddl-auto=validate",
            "spring.datasource.url=jdbc:h2:mem:pfd94;DB_CLOSE_DELAY=-1",
            "springdoc.api-docs.enabled=true",
            "springdoc.swagger-ui.enabled=true",
            "missionfacile.jwt.issuer=http://localhost:8080",
            "missionfacile.jwt.audience=missionfacile-api"
        })
@AutoConfigureMockMvc
@ActiveProfiles("local")
class Pfd94SocleApiTest {
    static final String PASSWORD = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void donnees(DynamicPropertyRegistry p) {
        p.add("missionfacile.demo.mot-de-passe", () -> PASSWORD);
    }

    @Autowired MockMvc mvc;
    @Autowired JwtEncoder encoder;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PasswordEncoder motsDePasse;
    @Autowired InitialisationLocaleService initialisation;

    String connecter(String email) throws Exception {
        String corps =
                mvc.perform(
                                post("/api/auth/login")
                                        .contentType("application/json")
                                        .content(
                                                "{\"email\":\""
                                                        + email
                                                        + "\",\"motDePasse\":\""
                                                        + PASSWORD
                                                        + "\"}"))
                        .andExpect(status().isOk())
                        .andExpect(header().string("Cache-Control", "no-store"))
                        .andExpect(jsonPath("$.tokenType").value("Bearer"))
                        .andExpect(jsonPath("$.expiresIn").value(900))
                        .andExpect(jsonPath("$.motDePasse").doesNotExist())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return JsonPath.read(corps, "$.accessToken");
    }

    String token(
            JwtEncoder emetteur,
            String issuer,
            List<String> audiences,
            Instant expiration,
            boolean expireClaim) {
        var c =
                JwtClaimsSet.builder()
                        .subject("entreprise@example.invalid")
                        .issuer(issuer)
                        .issuedAt(Instant.now().minusSeconds(3600));
        if (audiences != null) c.audience(audiences);
        if (expireClaim) c.expiresAt(expiration);
        return emetteur.encode(
                        JwtEncoderParameters.from(
                                JwsHeader.with(MacAlgorithm.HS256).build(), c.build()))
                .getTokenValue();
    }

    @Test
    void loginPuisIdentiteAvecCompteHashEtRoleReels() throws Exception {
        for (String email :
                List.of(
                        "entreprise@example.invalid",
                        "autre@example.invalid",
                        "alex.dupont@example.invalid",
                        "gestion@example.invalid")) {
            String jeton = connecter(email);
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + jeton))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.motDePasse").doesNotExist());
            var compte = utilisateurs.findByEmail(email).orElseThrow();
            assertNotEquals(PASSWORD, compte.getMotDePasse());
            assertTrue(motsDePasse.matches(PASSWORD, compte.getMotDePasse()));
        }
        long avant = utilisateurs.count();
        initialisation.initialiser(motsDePasse.encode(PASSWORD));
        assertEquals(avant, utilisateurs.count());
    }

    @Test
    void identifiantsInvalidesEtRoleInjecteSontRefuses() throws Exception {
        for (String email : List.of("entreprise@example.invalid", "absent@example.invalid"))
            mvc.perform(
                            post("/api/auth/login")
                                    .contentType("application/json")
                                    .content(
                                            "{\"email\":\""
                                                    + email
                                                    + "\",\"motDePasse\":\"incorrect\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(jsonPath("$.detail").value("Identifiants invalides"));
        mvc.perform(
                        post("/api/auth/login")
                                .contentType("application/json")
                                .content(
                                        "{\"email\":\"entreprise@example.invalid\",\"motDePasse\":\""
                                                + PASSWORD
                                                + "\",\"role\":\"GESTIONNAIRE\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tokensExpiresMauvaisIssuerAudienceSignatureEtClaimAbsentSontRefuses() throws Exception {
        SecretKey autreCle =
                new SecretKeySpec(
                        UUID.randomUUID().toString().repeat(2).getBytes(StandardCharsets.UTF_8),
                        "HmacSHA256");
        JwtEncoder autre = new NimbusJwtEncoder(new ImmutableSecret<>(autreCle));
        for (String jeton :
                List.of(
                        token(
                                encoder,
                                "http://localhost:8080",
                                List.of("missionfacile-api"),
                                Instant.now().minusSeconds(120),
                                true),
                        token(
                                encoder,
                                "https://autre.example.invalid",
                                List.of("missionfacile-api"),
                                Instant.now().plusSeconds(120),
                                true),
                        token(
                                encoder,
                                "http://localhost:8080",
                                List.of("autre-api"),
                                Instant.now().plusSeconds(120),
                                true),
                        token(
                                autre,
                                "http://localhost:8080",
                                List.of("missionfacile-api"),
                                Instant.now().plusSeconds(120),
                                true),
                        token(
                                encoder,
                                "http://localhost:8080",
                                null,
                                Instant.now().plusSeconds(120),
                                true),
                        token(
                                encoder,
                                "http://localhost:8080",
                                List.of("missionfacile-api"),
                                Instant.now().plusSeconds(120),
                                false))) {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + jeton))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                    .andExpect(header().string("WWW-Authenticate", "Bearer"));
        }
    }

    @Test
    void routeInconnueAuthentifiee404SansToken401EtRessourceAbsente404() throws Exception {
        mvc.perform(get("/api/route-inexistante"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        String jeton = connecter("entreprise@example.invalid");
        mvc.perform(get("/api/route-inexistante").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isNotFound());
        mvc.perform(get("/route-inexistante").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isNotFound());
        mvc.perform(
                        post("/api/offres/999999/validation")
                                .header(
                                        "Authorization",
                                        "Bearer " + connecter("gestion@example.invalid")))
                .andExpect(status().isNotFound());
    }

    @Test
    void droitsProprietaireEtRoleRestentProtegesApresLogin() throws Exception {
        var entreprise = utilisateurs.findByEmail("entreprise@example.invalid").orElseThrow();
        String jeton = connecter("autre@example.invalid");
        mvc.perform(
                        get("/api/entreprises/{id}", entreprise.getId())
                                .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mvc.perform(post("/api/offres/1/validation").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isForbidden());
    }

    @Test
    void swaggerAfficheLesRoutesLivreesEtPermetBearerSansInventerLesControllersEtudiants()
            throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"));
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").isEmpty())
                .andExpect(
                        jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    @Autowired OffreRepository offres;
    @Autowired CandidatureRepository candidatures;

    Long creerParHttp(String entrepriseToken) throws Exception {
        String catalogue =
                mvc.perform(get("/api/competences"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        List<Number> ids = JsonPath.read(catalogue, "$[?(@.libelle == 'Java')].id");
        assertFalse(ids.isEmpty());
        String corps =
                """
                {"titre":"Mission de recette HTTP","description":"Parcours de bout en bout","lieu":"Bruxelles",
                 "dureeJours":20,"tjmMax":600.00,"competenceIds":[%d]}
                """
                        .formatted(ids.getFirst().longValue());
        String reponse =
                mvc.perform(
                                post("/api/offres")
                                        .header("Authorization", "Bearer " + entrepriseToken)
                                        .contentType("application/json")
                                        .content(corps))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.statut").value("BROUILLON"))
                        .andExpect(header().exists("Location"))
                        .andExpect(jsonPath("$.competences[0].libelle").value("Java"))
                        .andExpect(jsonPath("$.motDePasse").doesNotExist())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return ((Number) JsonPath.read(reponse, "$.id")).longValue();
    }

    @Test
    void recetteCompleteAvecLoginDuSocleEtControleursAmandineEtBernard() throws Exception {
        String entreprise = connecter("entreprise@example.invalid"),
                gestion = connecter("gestion@example.invalid"),
                consultant = connecter("alex.dupont@example.invalid");
        Long id = creerParHttp(entreprise);
        assertEquals(StatutOffre.BROUILLON, offres.findById(id).orElseThrow().getStatut());
        mvc.perform(get("/api/offres/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(
                        post("/api/offres/{id}/soumission", id)
                                .header("Authorization", "Bearer " + entreprise))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_VALIDATION"));
        mvc.perform(
                        post("/api/offres/{id}/validation", id)
                                .header("Authorization", "Bearer " + gestion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PUBLIEE"));
        mvc.perform(get("/api/offres/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.competences[0].libelle").value("Java"));
        mvc.perform(get("/api/offres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", Matchers.hasItem(id.intValue())));
        String cree =
                mvc.perform(
                                post("/api/offres/{id}/candidatures", id)
                                        .header("Authorization", "Bearer " + consultant)
                                        .contentType("application/json")
                                        .content(
                                                "{\"message\":\"Candidature de recette fictive\"}"))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        Long candidature = ((Number) JsonPath.read(cree, "$.id")).longValue();
        mvc.perform(get("/api/candidatures").header("Authorization", "Bearer " + entreprise))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", Matchers.hasItem(candidature.intValue())));
        for (String statut : List.of("PRESELECTIONNEE", "RETENUE"))
            mvc.perform(
                            patch("/api/candidatures/{id}/statut", candidature)
                                    .header("Authorization", "Bearer " + entreprise)
                                    .contentType("application/json")
                                    .content("{\"statut\":\"" + statut + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statut").value(statut));
        assertEquals(
                StatutCandidature.RETENUE,
                candidatures.findById(candidature).orElseThrow().getStatut());
    }

    @Test
    void deuxSoumissionsConcurrentesNeTraitentPasDeuxFoisLeBrouillon() throws Exception {
        String entreprise = connecter("entreprise@example.invalid");
        Long id = creerParHttp(entreprise);
        var depart = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var premier = pool.submit(() -> soumettreEnParallele(id, entreprise, depart));
            var second = pool.submit(() -> soumettreEnParallele(id, entreprise, depart));
            depart.countDown();
            var codes =
                    new ArrayList<>(
                            List.of(
                                    premier.get(20, TimeUnit.SECONDS),
                                    second.get(20, TimeUnit.SECONDS)));
            Collections.sort(codes);
            assertEquals(List.of(200, 409), codes);
        }
        assertEquals(StatutOffre.EN_VALIDATION, offres.findById(id).orElseThrow().getStatut());
    }

    int soumettreEnParallele(Long id, String jeton, CountDownLatch depart) throws Exception {
        depart.await();
        return mvc.perform(
                        post("/api/offres/{id}/soumission", id)
                                .header("Authorization", "Bearer " + jeton))
                .andReturn()
                .getResponse()
                .getStatus();
    }
}
