package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.rest.controller.CandidatureController;
import be.profacile.missionfacile.rest.controller.CompetenceController;
import be.profacile.missionfacile.rest.controller.ConsultantController;
import be.profacile.missionfacile.rest.controller.EntrepriseController;
import be.profacile.missionfacile.rest.controller.OffreCandidatureController;
import be.profacile.missionfacile.rest.controller.OffreController;
import be.profacile.missionfacile.rest.controller.OffreValidationController;
import be.profacile.missionfacile.rest.dto.response.CandidatureResponse;
import be.profacile.missionfacile.rest.dto.response.CompetenceResponse;
import be.profacile.missionfacile.rest.dto.response.ConsultantResponse;
import be.profacile.missionfacile.rest.dto.response.EntrepriseResponse;
import be.profacile.missionfacile.rest.dto.response.OffreResponse;
import be.profacile.missionfacile.rest.dto.response.OffreValidationResponse;
import be.profacile.missionfacile.rest.dto.response.UtilisateurResponse;

import jakarta.persistence.Entity;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    OffreController.class,
                    CompetenceController.class,
                    CandidatureMapper.class,
                    CompetenceMapper.class,
                    ConsultantMapper.class,
                    EntrepriseMapper.class,
                    OffreMapper.class,
                    OffreValidationMapper.class,
                    UtilisateurMapper.class,
                    CandidatureController.class,
                    ConsultantController.class,
                    EntrepriseController.class,
                    OffreCandidatureController.class,
                    OffreValidationController.class
                }) {
            try (var source =
                    classe.getResourceAsStream(
                            "/" + classe.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(
                        code.contains("be/profacile/missionfacile/domain/repository/"),
                        classe.getSimpleName());
                assertFalse(
                        code.contains("jakarta/persistence/EntityManager"), classe.getSimpleName());
            }
        }
    }

    @Test
    void reponsesSansEntitesNiSecrets() {
        for (Class<?> dto :
                new Class<?>[] {
                    CandidatureResponse.class,
                    CompetenceResponse.class,
                    ConsultantResponse.class,
                    EntrepriseResponse.class,
                    OffreResponse.class,
                    OffreValidationResponse.class,
                    UtilisateurResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(composant.getType().isAnnotationPresent(Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
