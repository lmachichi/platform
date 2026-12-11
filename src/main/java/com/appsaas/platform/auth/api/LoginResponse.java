
package com.appsaas.platform.auth.api;


/**
 * DTO (Data Transfer Object) représentant la réponse
 * envoyée au client après une authentification réussie.
 *
 * Cette classe appartient à la couche API.
 *
 * Son rôle est de transporter les informations nécessaires
 * au client pour utiliser les endpoints protégés de notre API.
 *
 * Elle contient trois informations :
 *
 * - accessToken : le token JWT généré par JwtService.
 * - tokenType   : le type d'authentification, ici Bearer.
 * - expiresIn   : la durée de validité du token en secondes.
 *
 * IMPORTANT :
 * Cette classe ne contient aucune logique métier.
 * Elle sert uniquement à structurer les données retournées
 * par AuthController.
 */
public class LoginResponse {

    // ==========================================================
    // 1. ATTRIBUTS DE LA RÉPONSE
    // ==========================================================

    // Token JWT permettant au client de s'authentifier
    // auprès des endpoints protégés de notre application.
    //
    // Ce token est généré par JwtService après que
    // AuthService a vérifié les identifiants de l'utilisateur.
    //
    // private :
    // L'attribut est accessible directement uniquement
    // depuis cette classe.
    //
    // final :
    // La référence ne pourra plus être modifiée
    // après son initialisation dans le constructeur.
    private final String accessToken;


    // Type du token utilisé par le client.
    //
    // Dans notre application, nous utilisons "Bearer".
    //
    // Le client devra transmettre le token dans l'en-tête HTTP :
    //
    // Authorization: Bearer <accessToken>
    private final String tokenType;


    // Durée de validité du token exprimée en secondes.
    //
    // Le type long permet de représenter des nombres entiers
    // sur une plage plus importante que le type int.
    //
    // Dans notre application :
    // 900 secondes = 15 minutes.
    private final long expiresIn;


    // ==========================================================
    // 2. CONSTRUCTEUR
    // ==========================================================

    /**
     * Constructeur permettant de créer une réponse de connexion.
     *
     * Il reçoit les trois informations nécessaires
     * et les affecte aux attributs de la classe.
     *
     * @param accessToken token JWT généré par JwtService
     * @param tokenType type du token, par exemple Bearer
     * @param expiresIn durée de validité du token en secondes
     */
    public LoginResponse(
            String accessToken,
            String tokenType,
            long expiresIn
    ) {

        // Affecte le token reçu à l'attribut de la classe.
        //
        // this.accessToken représente l'attribut.
        // accessToken représente le paramètre du constructeur.
        this.accessToken = accessToken;

        // Affecte le type du token à l'attribut correspondant.
        this.tokenType = tokenType;

        // Affecte la durée de validité du token.
        this.expiresIn = expiresIn;
    }


    // ==========================================================
    // 3. GETTERS : ACCÉDER AUX INFORMATIONS
    // ==========================================================

    /**
     * Retourne le token JWT.
     *
     * Spring utilise cette méthode pour accéder à la valeur
     * lors de la conversion du DTO en JSON.
     */
    public String getAccessToken() {
        return accessToken;
    }


    /**
     * Retourne le type du token.
     *
     * Dans notre cas, la valeur est "Bearer".
     */
    public String getTokenType() {
        return tokenType;
    }


    /**
     * Retourne la durée de validité du token en secondes.
     *
     * Exemple :
     * 900 signifie que le token est valable pendant 15 minutes.
     */
    public long getExpiresIn() {
        return expiresIn;
    }
}
