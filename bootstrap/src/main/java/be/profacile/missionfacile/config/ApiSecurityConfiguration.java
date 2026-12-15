package be.profacile.missionfacile.config;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ApiSecurityConfiguration {
    @Bean
    SecurityFilterChain apiSecurity(
            HttpSecurity http, @Value("${springdoc.api-docs.enabled:false}") boolean documentation)
            throws Exception {
        AuthenticationEntryPoint nonAuthentifie =
                (req, res, ex) -> {
                    res.setHeader("WWW-Authenticate", "Bearer");
                    res.setStatus(401);
                    res.setContentType("application/problem+json");
                    res.setCharacterEncoding("UTF-8");
                    res.getWriter()
                            .write(
                                    "{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401,\"detail\":\"Authentification"
                                        + " requise ou jeton invalide\"}");
                };
        return http.cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth -> {
                            // Laisser le dispatch d'erreur restituer le code initial, sans le
                            // transformer en 401.
                            auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                            auth.requestMatchers(
                                            HttpMethod.GET,
                                            "/actuator/health",
                                            "/actuator/health/liveness",
                                            "/actuator/health/readiness")
                                    .permitAll();
                            auth.requestMatchers("/actuator/**").denyAll();
                            auth.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll();
                            auth.requestMatchers(
                                            HttpMethod.GET,
                                            "/api/offres",
                                            "/api/offres/*",
                                            "/api/competences")
                                    .permitAll();
                            if (documentation)
                                auth.requestMatchers(
                                                HttpMethod.GET,
                                                "/v3/api-docs",
                                                "/v3/api-docs/**",
                                                "/swagger-ui.html",
                                                "/swagger-ui/**")
                                        .permitAll();
                            // Une requête inconnue authentifiée arrive à MVC et reçoit 404 ;
                            // sans jeton, une route non publique reste 401 (sécurité avant
                            // routage).
                            auth.anyRequest().authenticated();
                        })
                .exceptionHandling(
                        errors ->
                                errors.authenticationEntryPoint(nonAuthentifie)
                                        .accessDeniedHandler(
                                                (req, res, ex) -> {
                                                    res.setStatus(403);
                                                    res.setContentType("application/problem+json");
                                                    res.setCharacterEncoding("UTF-8");
                                                    res.getWriter()
                                                            .write(
                                                                    "{\"type\":\"about:blank\",\"title\":\"Forbidden\",\"status\":403,\"detail\":\"Accès"
                                                                        + " interdit\"}");
                                                }))
                .oauth2ResourceServer(
                        resource ->
                                resource.jwt(jwt -> {}).authenticationEntryPoint(nonAuthentifie))
                .build();
    }
}
