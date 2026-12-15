package be.profacile.missionfacile.production;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

/** Paramètres de déploiement validés avant d'accepter des requêtes. */
@Configuration
@Profile("prod")
public class ProductionConfiguration {
    @Bean
    static BeanFactoryPostProcessor verifierAvantInitialisation(Environment environment) {
        return beanFactory -> verifier(environment);
    }

    public static void verifier(Environment env) {
        if (env.acceptsProfiles(Profiles.of("local")))
            throw new IllegalStateException("Les profils prod et local sont incompatibles");
        if (!requis(env, "spring.datasource.url").startsWith("jdbc:postgresql://"))
            throw new IllegalStateException("PostgreSQL est obligatoire en production");
        requis(env, "spring.datasource.username");
        requis(env, "spring.datasource.password");
        if (!"validate".equals(env.getProperty("spring.jpa.hibernate.ddl-auto")))
            throw new IllegalStateException("Hibernate doit seulement valider le schéma");
        if (!env.getProperty("spring.flyway.enabled", Boolean.class, false)
                || !env.getProperty("spring.flyway.clean-disabled", Boolean.class, false))
            throw new IllegalStateException("Flyway requis ; nettoyage interdit");
        for (String origin : requis(env, "app.cors.allowed-origins").split(",")) {
            URI uri = URI.create(origin.strip());
            if (!"https".equals(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getUserInfo() != null
                    || uri.getQuery() != null
                    || uri.getFragment() != null
                    || !uri.getPath().isEmpty())
                throw new IllegalStateException(
                        "CORS exige des origines HTTPS explicites sans chemin");
        }
    }

    private static String requis(Environment env, String nom) {
        String value = env.getRequiredProperty(nom);
        if (value.isBlank() || value.contains("${"))
            throw new IllegalStateException("Configuration requise : " + nom);
        return value;
    }

    private static void https(Environment env, String nom) {
        URI uri = URI.create(requis(env, nom));
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null)
            throw new IllegalStateException("URL HTTPS requise : " + nom);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(Environment env) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(
                Arrays.stream(env.getRequiredProperty("app.cors.allowed-origins").split(","))
                        .map(String::strip)
                        .toList());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        cors.setExposedHeaders(List.of("Location"));
        cors.setAllowCredentials(false);
        cors.setMaxAge(600L);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }
}
