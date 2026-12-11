package be.profacile.missionfacile.rest.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

class ArchitectureRestTest {
    @Test
    void transportSansAccesDirectALaBase() throws Exception {
        for (Class<?> classe :
                new Class<?>[] {
                    be.profacile.missionfacile.rest.mapper.CandidatureMapper.class,
                    be.profacile.missionfacile.rest.mapper.CompetenceMapper.class,
                    be.profacile.missionfacile.rest.mapper.ConsultantMapper.class,
                    be.profacile.missionfacile.rest.mapper.EntrepriseMapper.class,
                    be.profacile.missionfacile.rest.mapper.OffreMapper.class,
                    be.profacile.missionfacile.rest.mapper.OffreValidationMapper.class,
                    be.profacile.missionfacile.rest.mapper.UtilisateurMapper.class,
                    be.profacile.missionfacile.rest.controller.CandidatureController.class,
                    be.profacile.missionfacile.rest.controller.ConsultantController.class,
                    be.profacile.missionfacile.rest.controller.EntrepriseController.class,
                    be.profacile.missionfacile.rest.controller.OffreCandidatureController.class,
                    be.profacile.missionfacile.rest.controller.OffreValidationController.class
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
                    be.profacile.missionfacile.rest.dto.response.CandidatureResponse.class,
                    be.profacile.missionfacile.rest.dto.response.CompetenceResponse.class,
                    be.profacile.missionfacile.rest.dto.response.ConsultantResponse.class,
                    be.profacile.missionfacile.rest.dto.response.EntrepriseResponse.class,
                    be.profacile.missionfacile.rest.dto.response.OffreResponse.class,
                    be.profacile.missionfacile.rest.dto.response.OffreValidationResponse.class,
                    be.profacile.missionfacile.rest.dto.response.UtilisateurResponse.class
                }) {
            assertTrue(dto.isRecord());
            for (var composant : dto.getRecordComponents()) {
                String nom = composant.getName().toLowerCase();
                for (String interdit :
                        new String[] {"motdepasse", "password", "cheminchiffre", "consignesacces"})
                    assertFalse(nom.contains(interdit), dto.getSimpleName() + "." + nom);
                assertFalse(
                        composant.getType().isAnnotationPresent(jakarta.persistence.Entity.class));
                assertFalse(
                        composant
                                .getGenericType()
                                .getTypeName()
                                .matches(".*<(?:.*domain.model.*)>.*"));
            }
        }
    }
}
