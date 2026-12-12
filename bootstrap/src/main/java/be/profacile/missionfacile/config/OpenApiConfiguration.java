package be.profacile.missionfacile.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI missionFacileOpenApi() {
        return new OpenAPI()
                .info(new Info().title("MissionFacile — API pédagogique").version("Sprint 3"))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    OpenApiCustomizer routesPubliques() {
        return api -> {
            if (api.getPaths() != null)
                api.getPaths()
                        .forEach(
                                (path, item) ->
                                        item.readOperationsMap()
                                                .forEach(
                                                        (method, operation) -> {
                                                            boolean publique =
                                                                    method
                                                                                            == PathItem
                                                                                                    .HttpMethod
                                                                                                    .POST
                                                                                    && path.equals(
                                                                                            "/api/auth/login")
                                                                            || method
                                                                                            == PathItem
                                                                                                    .HttpMethod
                                                                                                    .GET
                                                                                    && (path.equals(
                                                                                                    "/api/competences")
                                                                                            || path
                                                                                                    .equals(
                                                                                                            "/api/offres")
                                                                                            || path
                                                                                                    .equals(
                                                                                                            "/api/offres/{id}"));
                                                            if (publique)
                                                                operation.setSecurity(List.of());
                                                        }));
        };
    }
}
