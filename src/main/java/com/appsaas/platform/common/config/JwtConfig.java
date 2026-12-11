
package com.appsaas.platform.common.config;

// ==========================================================
// 1. IMPORTATIONS JAVA
// ==========================================================

// Base64 permet d'encoder et de décoder des données
// sous forme de texte.
//
// Ici, nous l'utilisons pour convertir la variable JWT_SECRET
// en un tableau d'octets utilisable par Java.
import java.util.Base64;

// SecretKey représente une clé cryptographique secrète.
// Elle sera utilisée pour signer et vérifier les JWT.
import javax.crypto.SecretKey;

// SecretKeySpec permet de construire une clé cryptographique
// à partir d'un tableau d'octets et d'un algorithme précis.
import javax.crypto.spec.SecretKeySpec;

// ==========================================================
// 2. IMPORTATIONS NIMBUS
// ==========================================================

// ImmutableSecret permet de fournir une clé secrète
// à la bibliothèque cryptographique Nimbus.
//
// Nimbus est utilisée par Spring Security pour
// la génération et la vérification des JWT.
import com.nimbusds.jose.jwk.source.ImmutableSecret;

// ==========================================================
// 3. IMPORTATIONS SPRING
// ==========================================================

// @Value permet de récupérer une valeur provenant
// de application.properties ou d'une variable d'environnement.
import org.springframework.beans.factory.annotation.Value;

// @Bean indique à Spring que la méthode doit créer
// un objet qui sera enregistré dans le conteneur Spring.
import org.springframework.context.annotation.Bean;

// @Configuration indique que cette classe contient
// des paramètres de configuration de l'application.
import org.springframework.context.annotation.Configuration;

// ==========================================================
// 4. IMPORTATIONS SPRING SECURITY JWT
// ==========================================================

// MacAlgorithm définit l'algorithme cryptographique
// utilisé pour signer et vérifier les JWT.
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

// JwtDecoder est une interface responsable de la lecture
// et de la vérification des JWT reçus par l'API.
import org.springframework.security.oauth2.jwt.JwtDecoder;

// JwtEncoder est une interface responsable de la génération
// et de la signature des JWT.
import org.springframework.security.oauth2.jwt.JwtEncoder;

// NimbusJwtDecoder est l'implémentation de JwtDecoder
// qui utilise la bibliothèque Nimbus.
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

// NimbusJwtEncoder est l'implémentation de JwtEncoder
// qui utilise la bibliothèque Nimbus.
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;


/**
 * Configuration cryptographique des JWT de Platform.
 *
 * Cette classe appartient au package common.config.
 *
 * Elle configure les composants nécessaires à la sécurité JWT :
 *
 * 1. Charger la clé secrète depuis l'environnement.
 * 2. Vérifier que cette clé possède une longueur suffisante.
 * 3. Créer le composant qui signe les tokens.
 * 4. Créer le composant qui vérifie les tokens reçus.
 *
 * Notre application utilise l'algorithme HS256 :
 *
 * HMAC avec SHA-256.
 *
 * HS256 utilise une même clé secrète pour :
 * - Signer les tokens.
 * - Vérifier leur signature.
 *
 * IMPORTANT :
 * La clé secrète ne doit jamais être enregistrée directement
 * dans le code source ou envoyée au client.
 */
@Configuration
public class JwtConfig {

    // ==========================================================
    // 5. CRÉATION DE LA CLÉ SECRÈTE JWT
    // ==========================================================

    /**
     * Crée la clé cryptographique utilisée pour signer
     * et vérifier les tokens JWT.
     *
     * Cette méthode récupère la variable JWT_SECRET,
     * la décode depuis Base64 et construit une clé HMAC.
     *
     * @param jwtSecret clé secrète récupérée depuis l'environnement
     * @return une clé cryptographique compatible avec HS256
     */
    @Bean
    public SecretKey jwtSecretKey(

            // @Value demande à Spring de récupérer
            // la valeur associée à la propriété JWT_SECRET.
            //
            // Exemple dans l'environnement :
            //
            // JWT_SECRET=une_cle_secrete_encodee_en_base64
            //
            // Spring transmet automatiquement cette valeur
            // au paramètre jwtSecret.
            @Value("${JWT_SECRET}") String jwtSecret
    ) {

        // ------------------------------------------------------
        // ÉTAPE 1 : DÉCODER LA CLÉ BASE64
        // ------------------------------------------------------

        // La variable JWT_SECRET contient une chaîne encodée
        // au format Base64.
        //
        // Base64 est un format de représentation des données.
        // Ce n'est PAS un mécanisme de chiffrement.
        //
        // Base64.getDecoder() récupère le décodeur Base64.
        //
        // decode(jwtSecret) transforme la chaîne en tableau
        // de bytes (octets).
        //
        // Exemple :
        // String Base64 -> byte[]
        //
        // Ces octets représentent les données réelles
        // de notre clé cryptographique.
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);


        // ------------------------------------------------------
        // ÉTAPE 2 : VÉRIFIER LA LONGUEUR DE LA CLÉ
        // ------------------------------------------------------

        // keyBytes.length retourne le nombre d'octets
        // contenus dans le tableau.
        //
        // Nous exigeons exactement 32 octets.
        //
        // 1 octet = 8 bits.
        // 32 octets = 256 bits.
        //
        // Cette longueur correspond à la taille de clé
        // que nous avons choisie pour HS256.
        //
        // Si la longueur est incorrecte, nous arrêtons
        // le démarrage de l'application.
        //
        // Il vaut mieux refuser une configuration invalide
        // que démarrer avec une clé incorrecte.
        if (keyBytes.length != 32) {

            // IllegalStateException signale que l'application
            // rencontre un problème dans son état ou sa configuration.
            //
            // Ici, le problème concerne la longueur de JWT_SECRET.
            throw new IllegalStateException(
                    "JWT_SECRET doit contenir exactement 32 octets après décodage Base64."
            );
        }


        // ------------------------------------------------------
        // ÉTAPE 3 : CONSTRUIRE LA CLÉ CRYPTOGRAPHIQUE
        // ------------------------------------------------------

        // SecretKeySpec transforme le tableau d'octets
        // en un véritable objet représentant une clé secrète.
        //
        // Paramètre 1 :
        // keyBytes = les octets de notre clé.
        //
        // Paramètre 2 :
        // "HmacSHA256" = l'algorithme auquel cette clé est destinée.
        //
        // return retourne la clé créée à Spring.
        //
        // Comme cette méthode est annotée avec @Bean,
        // Spring conserve cette instance dans son conteneur.
        //
        // Les autres Beans pourront ensuite recevoir
        // automatiquement cette clé par injection.
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }


    // ==========================================================
    // 6. CRÉATION DU JWT ENCODER
    // ==========================================================

    /**
     * Fournit à Spring Security le composant responsable
     * de la génération et de la signature des JWT.
     *
     * @param secretKey clé secrète créée par jwtSecretKey()
     * @return un composant capable de signer les JWT
     */
    @Bean
    public JwtEncoder jwtEncoder(

            // Spring injecte automatiquement le Bean SecretKey
            // créé précédemment par la méthode jwtSecretKey().
            SecretKey secretKey
    ) {

        // ImmutableSecret fournit notre clé secrète
        // à la bibliothèque Nimbus.
        //
        // new ImmutableSecret<>(secretKey) :
        // Crée un objet contenant notre clé cryptographique.
        //
        // new NimbusJwtEncoder(...) :
        // Crée le composant chargé de signer les JWT.
        //
        // JwtService utilisera ce composant lorsqu'il appellera :
        //
        // jwtEncoder.encode(...)
        //
        // La signature permet ensuite de détecter
        // toute modification non autorisée du token.
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey)
        );
    }


    // ==========================================================
    // 7. CRÉATION DU JWT DECODER
    // ==========================================================

    /**
     * Fournit à Spring Security le composant responsable
     * de la vérification des JWT reçus par notre API.
     *
     * @param secretKey la même clé secrète utilisée pour signer les JWT
     * @return un composant capable de vérifier les JWT
     */
    @Bean
    public JwtDecoder jwtDecoder(

            // Spring injecte ici le même Bean SecretKey
            // que celui utilisé par JwtEncoder.
            SecretKey secretKey
    ) {

        // NimbusJwtDecoder.withSecretKey(secretKey) :
        // Crée un décodeur configuré avec notre clé secrète.
        //
        // Ce décodeur sera utilisé par Spring Security
        // lorsqu'un client enverra un JWT dans une requête HTTP.
        //
        // macAlgorithm(MacAlgorithm.HS256) :
        // Définit explicitement l'algorithme autorisé
        // pour vérifier la signature du token.
        //
        // build() :
        // Termine la configuration et retourne le JwtDecoder.
        //
        // Si la signature du token est invalide,
        // Spring Security refusera son authentification.
        return NimbusJwtDecoder.withSecretKey(secretKey)

                // Définit explicitement l'algorithme HS256.
                .macAlgorithm(MacAlgorithm.HS256)

                // Construit et retourne le composant JwtDecoder.
                .build();
    }
}
