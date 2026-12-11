
package com.appsaas.platform.auth.application;

// ==========================================================
// 1. EXCEPTION PERSONNALISÉE
// ==========================================================

/**
 * Exception personnalisée déclenchée lorsque les identifiants
 * fournis lors de la connexion sont incorrects.
 *
 * Cette exception appartient à la couche Application.
 *
 * Elle est utilisée par AuthService lorsque :
 *
 * - L'utilisateur n'existe pas dans le Tenant indiqué.
 * - Le compte utilisateur n'est pas actif.
 * - Le mot de passe fourni ne correspond pas au hash BCrypt.
 *
 * L'objectif est de signaler un échec d'authentification.
 *
 * Elle hérite de RuntimeException afin de pouvoir être
 * déclenchée sans obligation de déclaration dans la signature
 * des méthodes qui l'utilisent.
 */
public class InvalidCredentialsException extends RuntimeException {

    // ==========================================================
    // 2. CONSTRUCTEUR
    // ==========================================================

    /**
     * Construit une exception avec un message explicatif.
     *
     * @param message message décrivant l'erreur rencontrée
     */
    public InvalidCredentialsException(String message) {

        // super() appelle le constructeur de la classe parente
        // RuntimeException.
        //
        // Le message est transmis à RuntimeException
        // afin qu'il puisse être récupéré avec getMessage().
        //
        // Exemple :
        // throw new InvalidCredentialsException(
        //     "Identifiants incorrects"
        // );
        super(message);
    }
}
