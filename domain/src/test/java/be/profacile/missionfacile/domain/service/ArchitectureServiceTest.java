package be.profacile.missionfacile.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.domain.service.impl.*;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;

class ArchitectureServiceTest {
    private static final java.util.Map<Class<?>, Class<?>> SERVICES =
            java.util.Map.ofEntries(
                    java.util.Map.entry(
                            AuthentificationService.class, AuthentificationServiceImpl.class),
                    java.util.Map.entry(
                            InitialisationLocaleService.class,
                            InitialisationLocaleServiceImpl.class),
                    java.util.Map.entry(CandidatureService.class, CandidatureServiceImpl.class),
                    java.util.Map.entry(CompetenceService.class, CompetenceServiceImpl.class),
                    java.util.Map.entry(ConsultantService.class, ConsultantServiceImpl.class),
                    java.util.Map.entry(EntrepriseService.class, EntrepriseServiceImpl.class),
                    java.util.Map.entry(GestionnaireService.class, GestionnaireServiceImpl.class),
                    java.util.Map.entry(OffreService.class, OffreServiceImpl.class),
                    java.util.Map.entry(
                            OffreValidationService.class, OffreValidationServiceImpl.class),
                    java.util.Map.entry(UtilisateurService.class, UtilisateurServiceImpl.class));

    @Test
    void interfacesEtImplementationsDistinctes() {
        SERVICES.forEach(
                (contrat, impl) -> {
                    assertTrue(contrat.isInterface());
                    assertTrue(contrat.isAssignableFrom(impl));
                    assertEquals(contrat.getSimpleName() + "Impl", impl.getSimpleName());
                    assertEquals(
                            "be.profacile.missionfacile.domain.service.impl",
                            impl.getPackageName());
                });
    }

    @Test
    void servicesIndependantsDuTransportEtDeEntityManager() throws Exception {
        for (Class<?> impl : SERVICES.values()) {
            try (var source =
                    impl.getResourceAsStream("/" + impl.getName().replace('.', '/') + ".class")) {
                assertNotNull(source);
                String code = new String(source.readAllBytes(), StandardCharsets.ISO_8859_1);
                for (String interdit :
                        new String[] {
                            "jakarta/persistence/EntityManager",
                            "jakarta/persistence/PersistenceContext",
                            "be/profacile/missionfacile/rest/",
                            "org/springframework/web/",
                            "UnsupportedOperationException"
                        })
                    assertFalse(code.contains(interdit), impl.getSimpleName() + " : " + interdit);
            }
            for (var champ : impl.getDeclaredFields())
                if (champ.getType().getSimpleName().endsWith("Repository")) {
                    assertTrue(Modifier.isPrivate(champ.getModifiers()));
                    assertTrue(Modifier.isFinal(champ.getModifiers()));
                }
        }
    }
}
