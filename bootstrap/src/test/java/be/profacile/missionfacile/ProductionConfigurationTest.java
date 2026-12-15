package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;

import be.profacile.missionfacile.production.ProductionConfiguration;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class ProductionConfigurationTest {
    MockEnvironment valable() {
        return new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:postgresql://localhost/test")
                .withProperty("spring.datasource.username", "test")
                .withProperty("spring.datasource.password", "test-only")
                .withProperty("spring.jpa.hibernate.ddl-auto", "validate")
                .withProperty("spring.flyway.enabled", "true")
                .withProperty("spring.flyway.clean-disabled", "true")
                .withProperty("app.cors.allowed-origins", "https://frontend.example.invalid")
                .withProperty(
                        "spring.security.oauth2.resourceserver.jwt.issuer-uri",
                        "https://issuer.example.invalid")
                .withProperty(
                        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                        "https://issuer.example.invalid/jwks")
                .withProperty("app.jwt.audience", "missionfacile-api")
                .withProperty(
                        "menagefacile.acces.cle-base64",
                        java.util.Base64.getEncoder().encodeToString(new byte[32]));
    }

    @Test
    void accepteConfigurationExplicite() {
        assertDoesNotThrow(() -> ProductionConfiguration.verifier(valable()));
    }

    @Test
    void refuseBaseEphemereEtDdlDestructif() {
        assertThrows(
                IllegalStateException.class,
                () ->
                        ProductionConfiguration.verifier(
                                valable()
                                        .withProperty(
                                                "spring.datasource.url", "jdbc:h2:mem:test")));
        assertThrows(
                IllegalStateException.class,
                () ->
                        ProductionConfiguration.verifier(
                                valable()
                                        .withProperty(
                                                "spring.jpa.hibernate.ddl-auto", "create-drop")));
        assertThrows(
                IllegalStateException.class,
                () ->
                        ProductionConfiguration.verifier(
                                valable().withProperty("spring.flyway.clean-disabled", "false")));
    }

    @Test
    void refuseOriginesGeneriquesEtProfilsMelanges() {
        assertThrows(
                IllegalStateException.class,
                () ->
                        ProductionConfiguration.verifier(
                                valable().withProperty("app.cors.allowed-origins", "*")));
        assertThrows(
                IllegalStateException.class,
                () ->
                        ProductionConfiguration.verifier(
                                valable()
                                        .withProperty(
                                                "app.cors.allowed-origins",
                                                "https://site.invalid/chemin")));
        var env = valable();
        env.setActiveProfiles("prod", "local");
        assertThrows(IllegalStateException.class, () -> ProductionConfiguration.verifier(env));
    }
}
