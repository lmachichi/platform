
package com.appsaas.platform.common.config;

// Configuration Spring.
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configuration HTTP.
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

// Méthodes HTTP.
import org.springframework.http.HttpMethod;

// Gestion des sessions.
import org.springframework.security.config.http.SessionCreationPolicy;

// Chaîne de filtres.
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;


/**
 * Configure l’accès public aux routes de connexion, inscription et documentation,
 * puis exige un JWT pour les autres requêtes. Les contrôles de rôles sont activés.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Définit les routes publiques et configure les requêtes restantes en JWT sans session.
     *
     * @param http configuration HTTP de Spring Security.
     * @return chaîne de filtres de sécurité construite.
     * @throws Exception si la configuration de la chaîne échoue.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        // Règles d'accès aux endpoints.
        http.authorizeHttpRequests(authorize -> authorize

                // Interface Platform servie sous /v1.
                .requestMatchers(
                        "/v1",
                        "/v1/**",
                        "/",
                        "/favicon.ico",
                        "/robots.txt",
                        "/sitemap.xml",
                        "/assets/**",
                        "/css/**",
                        "/fonts/**",
                        "/images/**",
                        "/img/**",
                        "/js/**",
                        "/vendor/**",
                        "/media/**",
                        "/videos/**",
                        "/webfonts/**"
                ).permitAll()
                .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                .requestMatchers(new RegexRequestMatcher(
                        "^/(?!api(?:/|$)|swagger-ui(?:/|$)|v3(?:/|$)|error(?:/|$)).*\\.(?:html|css|js|mjs|png|jpe?g|gif|svg|webp|avif|ico|woff2?|ttf|otf|webmanifest|xml|txt|pdf|mp4|webm)$",
                        "GET"
                )).permitAll()

                // Connexion publique.
                .requestMatchers("/api/auth/login").permitAll()

                // Interface et schéma OpenAPI publics pour permettre la découverte de l'API.
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Création d'un tenant publique.
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/tenants"
                ).permitAll()

                // Toutes les autres routes nécessitent
                // une authentification valide.
                .requestMatchers("/error").permitAll()

                .anyRequest().authenticated()
        );

        // Application sans session HTTP.
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // Désactivation CSRF pour notre API Bearer JWT.
        http.csrf(csrf -> csrf.disable());

        // Configuration de l'authentification JWT.
        http.oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt -> jwt

                        // Utilise notre convertisseur personnalisé.
                        .jwtAuthenticationConverter(
                                new com.appsaas.platform.common.config.JwtAuthenticationConverter()
                        )
                )
        );

        return http.build();
    }
}
