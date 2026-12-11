
package com.appsaas.platform.users.domain;

// ==========================================================
// 1. ÉNUMÉRATION : USER STATUS
// ==========================================================

/**
 * Énumération représentant les différents statuts possibles
 * d'un compte utilisateur dans l'application Platform.
 *
 * Une énumération (enum) permet de définir un ensemble
 * de valeurs constantes et prédéfinies.
 *
 * Cela évite d'utiliser des chaînes de caractères libres
 * qui pourraient contenir des erreurs.
 *
 * Exemple :
 * Un utilisateur peut avoir le statut ACTIVE,
 * mais pas un statut inventé comme "EN COURS".
 */
public enum UserStatus {

    // ======================================================
    // 2. STATUTS POSSIBLES
    // ======================================================

    /**
     * ACTIVE :
     * Le compte utilisateur est actif.
     *
     * L'utilisateur peut normalement accéder
     * aux fonctionnalités autorisées de l'application.
     */
    ACTIVE,

    /**
     * INACTIVE :
     * Le compte utilisateur est désactivé.
     *
     * Il peut être temporairement empêché
     * d'utiliser son compte.
     */
    INACTIVE,

    /**
     * BLOCKED :
     * Le compte utilisateur est bloqué.
     *
     * L'accès à l'application doit être refusé
     * tant que le compte reste dans cet état.
     */
    BLOCKED
}
