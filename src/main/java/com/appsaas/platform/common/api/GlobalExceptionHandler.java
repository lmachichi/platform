
package com.appsaas.platform.common.api;

// ==========================================================
// 1. IMPORTATION DE NOTRE EXCEPTION PERSONNALISÉE
// ==========================================================

// Exception déclenchée lorsque les identifiants
// fournis lors de la connexion sont incorrects.
import com.appsaas.platform.auth.application.InvalidCredentialsException;
import com.appsaas.platform.accounts.application.AccountPasswordUnavailableException;

// ==========================================================
// 2. IMPORTATIONS JAVA
// ==========================================================

// Map permet de construire une réponse JSON sous forme clé/valeur.
import java.util.Map;

// ==========================================================
// 3. IMPORTATIONS SPRING HTTP
// ==========================================================

// HttpStatus contient les différents statuts HTTP.
// Exemple : 200 OK, 400 Bad Request, 401 Unauthorized.
import org.springframework.http.HttpStatus;

// ResponseEntity permet de construire une réponse HTTP
// en contrôlant son statut et son contenu.
import org.springframework.http.ResponseEntity;

// ==========================================================
// 4. IMPORTATIONS SPRING WEB
// ==========================================================

// @ExceptionHandler indique quelle exception une méthode traite.
import org.springframework.web.bind.annotation.ExceptionHandler;

// @RestControllerAdvice centralise la gestion des exceptions
// provenant des différents contrôleurs REST.
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.LinkedHashMap;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.dao.DataIntegrityViolationException;

// ==========================================================
// 5. GESTIONNAIRE GLOBAL DES EXCEPTIONS
// ==========================================================

/**
 * Gestionnaire global des exceptions de notre API.
 *
 * Son rôle est de centraliser la gestion des erreurs
 * qui peuvent survenir dans les différents contrôleurs.
 *
 * Il permet de transformer certaines exceptions Java
 * en réponses HTTP adaptées au client.
 *
 * Exemple :
 *
 * AuthService déclenche InvalidCredentialsException.
 * Ce gestionnaire intercepte cette exception.
 * L'API retourne alors une réponse HTTP 401 Unauthorized.
 *
 * Cela évite de répéter la même gestion des erreurs
 * dans chaque contrôleur.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Convertit l’indisponibilité d’un ancien secret en conflit métier HTTP 409. */
    @ExceptionHandler(AccountPasswordUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleAccountPasswordUnavailable(
            AccountPasswordUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }

    // ======================================================
    // 6. GESTION DES ERREURS D'AUTHENTIFICATION
    // ======================================================

    /**
     * Intercepte les erreurs d'authentification.
     *
     * Cette méthode est appelée automatiquement par Spring
     * lorsqu'une InvalidCredentialsException est déclenchée
     * pendant le traitement d'une requête HTTP.
     *
     * @param exception exception contenant le message d'erreur
     * @return réponse HTTP 401 avec un message JSON
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(

            // Spring transmet automatiquement à cette méthode
            // l'exception qui a été déclenchée.
            InvalidCredentialsException exception

    ) {

        // Construit un objet JSON contenant le message d'erreur.
        //
        // Exemple :
        // {
        //     "message": "Identifiants incorrects"
        // }
        Map<String, String> errorResponse = Map.of(
                "message",
                exception.getMessage()
        );

        // Construit la réponse HTTP.
        //
        // status(HttpStatus.UNAUTHORIZED) :
        // Définit le statut HTTP 401.
        //
        // body(errorResponse) :
        // Place notre objet JSON dans le corps de la réponse.
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> response = Map.of(
                "message", "Les données envoyées sont invalides.",
                "errors", errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // ======================================================
// 7. GESTION DES ERREURS DE LOGIQUE MÉTIER
// ======================================================

    /**
     * Intercepte les arguments invalides détectés
     * pendant l'exécution de la logique métier.
     *
     * Exemple : adresse email déjà utilisée.
     *
     * @param exception exception contenant le message
     * @return réponse HTTP 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException exception) {

        Map<String, String> errorResponse = Map.of(
                "message",
                exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    // ======================================================
// GESTION DES RESSOURCES INTROUVABLES
// ======================================================

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            EntityNotFoundException exception) {

        Map<String, String> errorResponse = Map.of(
                "message",
                exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    // ======================================================
// GESTION DES ACCÈS INTERDITS
// ======================================================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(
            AccessDeniedException exception) {

        Map<String, String> errorResponse = Map.of(
                "message",
                "Accès interdit"
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorResponse);
    }

    // ======================================================
// GESTION DES CONFLITS DE DONNÉES
// ======================================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {

        Map<String, String> errorResponse = Map.of(
                "message",
                "Impossible d'enregistrer les données : un conflit existe."
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }


    // ======================================================
// GESTION DES ERREURS INTERNES
// ======================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleInternalServerError(
            Exception exception) {

        Map<String, String> errorResponse = Map.of(
                "message",
                "Une erreur interne est survenue. Veuillez réessayer plus tard."
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}
