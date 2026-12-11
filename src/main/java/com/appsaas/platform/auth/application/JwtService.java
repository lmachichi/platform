
package com.appsaas.platform.auth.application;

// ==========================================================
// 1. IMPORTATIONS JAVA
// ==========================================================

import java.time.Instant;
import java.time.temporal.ChronoUnit;

// ==========================================================
// 2. IMPORTATIONS SPRING SECURITY JWT
// ==========================================================

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;

// ==========================================================
// 3. IMPORTATIONS SPRING
// ==========================================================

import org.springframework.stereotype.Service;

// ==========================================================
// 4. IMPORTATION DE NOTRE ENTITÉ USER
// ==========================================================

import com.appsaas.platform.users.domain.User;


/**
 * Service responsable de la génération des tokens JWT.
 *
 * JWT signifie JSON Web Token.
 *
 * Un JWT est un jeton signé qui permet à notre application
 * d'identifier un utilisateur lors de ses requêtes HTTP.
 *
 * Ce service reçoit un utilisateur déjà authentifié
 * et construit un token contenant certaines informations :
 *
 * - L'identifiant de l'utilisateur.
 * - L'identifiant de son entreprise (Tenant), si applicable.
 * - Son adresse email.
 * - Son rôle.
 * - Sa date de création.
 * - Sa date d'expiration.
 *
 * IMPORTANT :
 * Un JWT signé n'est pas automatiquement chiffré.
 * Son contenu peut être lu par celui qui possède le token.
 * Il ne faut donc jamais y placer un mot de passe.
 */
@Service
public class JwtService {

    // ==========================================================
    // 5. DÉPENDANCE JWT ENCODER
    // ==========================================================

    // Composant responsable de la génération
    // et de la signature cryptographique du JWT.
    //
    // Il est configuré dans notre classe JwtConfig.
    private final JwtEncoder jwtEncoder;


    // ==========================================================
    // 6. CONSTRUCTEUR ET INJECTION DE DÉPENDANCES
    // ==========================================================

    /**
     * Spring fournit automatiquement le JwtEncoder configuré.
     *
     * @param jwtEncoder composant qui génère et signe le JWT
     */
    public JwtService(JwtEncoder jwtEncoder) {

        // this.jwtEncoder représente l'attribut de la classe.
        // jwtEncoder représente le paramètre du constructeur.
        this.jwtEncoder = jwtEncoder;
    }


    // ==========================================================
    // 7. GÉNÉRATION DU TOKEN JWT
    // ==========================================================

    /**
     * Génère un token JWT pour un utilisateur déjà authentifié.
     *
     * Cette méthode ne vérifie pas le mot de passe.
     * Cette vérification a déjà été effectuée par AuthService.
     *
     * @param user utilisateur dont les identifiants ont été vérifiés
     * @return token JWT signé sous forme de String
     */
    public String generateToken(User user) {

        // ------------------------------------------------------
        // ÉTAPE 1 : RÉCUPÉRER LA DATE DE CRÉATION DU TOKEN
        // ------------------------------------------------------

        // Instant.now() récupère l'instant actuel en UTC.
        Instant issuedAt = Instant.now();


        // ------------------------------------------------------
        // ÉTAPE 2 : DÉFINIR LA DATE D'EXPIRATION
        // ------------------------------------------------------

        // Le token sera valide pendant 15 minutes.
        Instant expiresAt = issuedAt.plus(15, ChronoUnit.MINUTES);


        // ------------------------------------------------------
        // ÉTAPE 3 : CONSTRUIRE LES CLAIMS DU JWT
        // ------------------------------------------------------

        // JwtClaimsSet.Builder permet de construire
        // progressivement les informations du JWT.
        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()

                // SUBJECT (sub) :
                // Identifiant UUID de l'utilisateur.
                .subject(user.getId().toString())

                // EMAIL :
                // Adresse email de l'utilisateur.
                .claim("email", user.getEmail())

                // ROLE :
                // Rôle de l'utilisateur.
                //
                // Exemple :
                // OWNER, ADMIN, USER ou SUPER_ADMIN.
                .claim("role", user.getRole().name())

                // IAT :
                // Date de création du token.
                .issuedAt(issuedAt)

                // EXP :
                // Date d'expiration du token.
                .expiresAt(expiresAt);


        // ------------------------------------------------------
        // ÉTAPE 4 : AJOUTER LE TENANT ID SI NÉCESSAIRE
        // ------------------------------------------------------

        // Un utilisateur standard appartient à un Tenant.
        //
        // Un SUPER_ADMIN n'appartient à aucun Tenant.
        //
        // On ajoute donc tenantId uniquement lorsque
        // l'utilisateur possède effectivement un Tenant.
        if (user.getTenant() != null) {

            claimsBuilder.claim(
                    "tenantId",
                    user.getTenant().getId().toString()
            );
        }


        // ------------------------------------------------------
        // ÉTAPE 5 : FINALISER LES CLAIMS
        // ------------------------------------------------------

        // build() termine la construction des claims.
        JwtClaimsSet claims = claimsBuilder.build();


        // ------------------------------------------------------
        // ÉTAPE 6 : DÉFINIR L'ALGORITHME DE SIGNATURE
        // ------------------------------------------------------

        // HS256 signifie HMAC avec SHA-256.
        //
        // La même clé secrète sert à signer
        // et à vérifier le token.
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();


        // ------------------------------------------------------
        // ÉTAPE 7 : GÉNÉRER ET SIGNER LE JWT
        // ------------------------------------------------------

        // JwtEncoder génère et signe le token.
        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        );


        // ------------------------------------------------------
        // ÉTAPE 8 : RETOURNER LE TOKEN
        // ------------------------------------------------------

        // Retourne le JWT complet sous forme de String.
        //
        // Le client l'enverra dans ses requêtes HTTP :
        //
        // Authorization: Bearer <token>
        return jwt.getTokenValue();
    }
}
