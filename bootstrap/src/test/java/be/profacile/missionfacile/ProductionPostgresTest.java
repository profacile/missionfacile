package be.profacile.missionfacile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Connection;
import java.util.Base64;
import java.util.UUID;

import javax.sql.DataSource;

/**
 * Base dédiée jetable : migrations réelles, validation Hibernate et HTTP de production. Le décodeur
 * est doublé ici ; les validations cryptographiques/claims ont leurs propres tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
@EnabledIfEnvironmentVariable(named = "POSTGRES_TEST_URL", matches = "jdbc:postgresql:.*")
class ProductionPostgresTest {
    static final String SECRET = UUID.randomUUID().toString() + UUID.randomUUID();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> System.getenv("POSTGRES_TEST_URL"));
        r.add(
                "spring.datasource.username",
                () -> System.getenv().getOrDefault("POSTGRES_TEST_USER", "postgres"));
        r.add(
                "spring.datasource.password",
                () -> System.getenv().getOrDefault("POSTGRES_TEST_PASSWORD", "ci-test-only"));
        r.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        r.add("spring.flyway.enabled", () -> "true");
        r.add("app.cors.allowed-origins", () -> "https://frontend.example.invalid");
        r.add(
                "spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> "https://issuer.example.invalid");
        r.add(
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                () -> "https://issuer.example.invalid/jwks");
        r.add("app.jwt.audience", () -> "missionfacile-api");
        r.add("missionfacile.jwt.secret", () -> SECRET);
        r.add("missionfacile.jwt.issuer", () -> "https://issuer.example.invalid");
        r.add(
                "pharmashare.jwt.secret-base64",
                () ->
                        Base64.getEncoder()
                                .encodeToString(
                                        SECRET.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        r.add(
                "menagefacile.acces.cle-base64",
                () ->
                        Base64.getEncoder()
                                .encodeToString(
                                        java.util.Arrays.copyOf(
                                                SECRET.getBytes(
                                                        java.nio.charset.StandardCharsets.UTF_8),
                                                32)));
    }

    @MockitoBean JwtDecoder decoder;
    @Autowired DataSource datasource;
    @Autowired Flyway flyway;
    @Autowired MockMvc mvc;
    @Autowired ApplicationContext context;

    @Test
    void migrationsValidesEtEcrituresDurablesAvecRollback() throws Exception {
        flyway.validate();
        assertNotNull(flyway.info().current());
        String id = UUID.randomUUID().toString();
        try (var connection = datasource.getConnection()) {
            connection
                    .createStatement()
                    .execute(
                            "create table if not exists verification_production (id varchar(80)"
                                    + " primary key)");
            connection.setAutoCommit(false);
            inserer(connection, id);
            connection.commit();
        }
        try {
            try (var connection = datasource.getConnection()) {
                var query =
                        connection.prepareStatement(
                                "select count(*) from verification_production where id=?");
                query.setString(1, id);
                var result = query.executeQuery();
                result.next();
                assertEquals(1, result.getInt(1));
                connection.setAutoCommit(false);
                inserer(connection, id + "-refus");
                connection.rollback();
            }
            try (var connection = datasource.getConnection()) {
                var query =
                        connection.prepareStatement(
                                "select count(*) from verification_production where id=?");
                query.setString(1, id + "-refus");
                var result = query.executeQuery();
                result.next();
                assertEquals(0, result.getInt(1));
            }
        } finally {
            try (var connection = datasource.getConnection();
                    var query =
                            connection.prepareStatement(
                                    "delete from verification_production where id=?")) {
                query.setString(1, id);
                query.executeUpdate();
            }
        }
    }

    static void inserer(Connection c, String id) throws Exception {
        try (var query = c.prepareStatement("insert into verification_production(id) values (?)")) {
            query.setString(1, id);
            query.executeUpdate();
        }
    }

    @Test
    void santeMinimaleEtSecretsNonExposes() throws Exception {
        mvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
        assertTrue(
                context
                        .getBeansWithAnnotation(
                                org.springframework.context.annotation.Profile.class)
                        .values()
                        .stream()
                        .noneMatch(
                                bean ->
                                        bean.getClass()
                                                .getName()
                                                .contains(".local.DonneesLocales")));
    }

    @Test
    void corsLimiteAuFrontendConfigure() throws Exception {
        mvc.perform(
                        options("/api/test")
                                .header("Origin", "https://frontend.example.invalid")
                                .header("Access-Control-Request-Method", "POST")
                                .header(
                                        "Access-Control-Request-Headers",
                                        "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(
                        header().string(
                                        "Access-Control-Allow-Origin",
                                        "https://frontend.example.invalid"));
        mvc.perform(
                        options("/api/test")
                                .header("Origin", "https://autre.example.invalid")
                                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
