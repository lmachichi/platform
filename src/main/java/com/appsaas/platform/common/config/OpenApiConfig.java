package com.appsaas.platform.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure les métadonnées OpenAPI et l'authentification JWT de Swagger UI.
 * Les routes sont décrites à partir des contrôleurs Spring MVC.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Déclare la documentation de l'API et le schéma Bearer JWT.
     *
     * @return définition OpenAPI consommée par Swagger UI.
     */
    @Bean
    public OpenAPI platformOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Platform SaaS")
                        .description("API multi-tenant de gestion des entreprises, utilisateurs et authentification. Les accès effectifs sont contrôlés par le JWT et les règles de rôle du serveur.")
                        .version("0.0.1-SNAPSHOT")
                        .contact(new Contact().name("Équipe Platform")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Jeton JWT obtenu par POST /api/auth/login. Saisir le jeton sans préfixe Bearer.")));
    }
}
