package com.appsaas.platform.security.application;

// ==========================================================
// PERMISSIONS RBAC DE PLATFORM
// ==========================================================

/**
 * Centralise les règles de gestion des rôles.
 *
 * OWNER : contrôle de son entreprise.
 * ADMIN : gestion opérationnelle.
 * USER  : utilisation des fonctionnalités.
 *
 * Les contrôles d'appartenance au tenant restent obligatoires.
 */
public final class RolePermissions {

    // Empêche l'instanciation de cette classe.
    private RolePermissions() {
    }

    // ------------------------------------------------------
    // PERMISSIONS DE GESTION DES UTILISATEURS
    // ------------------------------------------------------

    /**
     * OWNER et ADMIN peuvent consulter les utilisateurs.
     */
    public static final String[] VIEW_USERS = {
            "ROLE_OWNER",
            "ROLE_ADMIN"
    };

    /**
     * OWNER et ADMIN peuvent créer des utilisateurs USER.
     */
    public static final String[] CREATE_USER = {
            "ROLE_OWNER",
            "ROLE_ADMIN"
    };

    /**
     * Seul OWNER peut créer un ADMIN.
     */
    public static final String[] CREATE_ADMIN = {
            "ROLE_OWNER"
    };

    /**
     * Seul OWNER peut supprimer un utilisateur.
     */
    public static final String[] DELETE_USER = {
            "ROLE_OWNER"
    };

    /**
     * OWNER et ADMIN peuvent modifier les utilisateurs,
     * mais les limites sur les rôles modifiables
     * seront vérifiées dans le service.
     */
    public static final String[] UPDATE_USER = {
            "ROLE_OWNER",
            "ROLE_ADMIN"
    };

    // ------------------------------------------------------
    // PERMISSIONS DE GESTION DU TENANT
    // ------------------------------------------------------

    /**
     * Seul OWNER peut gérer les paramètres du tenant.
     */
    public static final String[] MANAGE_TENANT = {
            "ROLE_OWNER"
    };
}
