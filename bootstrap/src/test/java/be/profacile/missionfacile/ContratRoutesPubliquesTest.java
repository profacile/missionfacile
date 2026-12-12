package be.profacile.missionfacile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import be.profacile.missionfacile.config.ApiSecurityConfiguration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = ContratRoutesPubliquesTest.Sonde.class)
@Import({ApiSecurityConfiguration.class, ContratRoutesPubliquesTest.Sonde.class})
class ContratRoutesPubliquesTest {
    @MockitoBean JwtDecoder decoder;
    @Autowired MockMvc mvc;

    /** Sonde de test uniquement : aucune implémentation du travail PFD-80 dans main. */
    @RestController
    static class Sonde {
        @GetMapping({
            "/api/competences",
            "/api/offres",
            "/api/offres/12",
            "/api/offres/12/candidatures"
        })
        String lire() {
            return "sonde";
        }
    }

    @Test
    void competencesEtCatalogueSontPublicsMaisPasLesCandidatures() throws Exception {
        mvc.perform(get("/api/competences")).andExpect(status().isOk());
        mvc.perform(get("/api/offres")).andExpect(status().isOk());
        mvc.perform(get("/api/offres/12")).andExpect(status().isOk());
        mvc.perform(get("/api/offres/12/candidatures")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/offres")).andExpect(status().isUnauthorized());
    }
}
