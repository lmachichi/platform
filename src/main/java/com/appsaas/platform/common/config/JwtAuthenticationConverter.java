
package com.appsaas.platform.common.config;

// Convertit les claims du JWT en autorités Spring Security.
import org.springframework.core.convert.converter.Converter;

// Représente le JWT reçu.
import org.springframework.security.oauth2.jwt.Jwt;

// Représente les autorités accordées à un utilisateur.
import org.springframework.security.core.GrantedAuthority;

// Représente une autorité simple comme ROLE_OWNER.
import org.springframework.security.core.authority.SimpleGrantedAuthority;

// Convertit le JWT en objet Authentication.
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

// Liste des autorités.
import java.util.Collection;
import java.util.Collections;

// Convertisseur responsable de la lecture du rôle dans le JWT.
/**
 * Convertit le claim de rôle d’un JWT vérifié en autorité Spring Security.
 */
public class JwtAuthenticationConverter
        implements Converter<Jwt, JwtAuthenticationToken> {

    /**
     * Convertit les claims du JWT en authentification Spring Security.
     *
     * @param jwt jeton vérifié par le décodeur configuré.
     * @return authentification contenant les autorités extraites.
     */
    @Override
    public JwtAuthenticationToken convert(Jwt jwt) {

        // Récupère le rôle contenu dans le JWT.
        String role = jwt.getClaimAsString("role");

        // Prépare la liste des autorisations.
        Collection<GrantedAuthority> authorities;

        if (role == null || role.isBlank()) {

            // Aucun rôle : aucune autorité accordée.
            authorities = Collections.emptyList();

        } else {

            // Transforme OWNER en ROLE_OWNER,
            // ADMIN en ROLE_ADMIN,
            // USER en ROLE_USER.
            authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + role)
            );
        }

        // Construit l'utilisateur authentifié par Spring Security.
        // Le subject du JWT reste son identifiant utilisateur.
        return new JwtAuthenticationToken(
                jwt,
                authorities,
                jwt.getSubject()
        );
    }
}
