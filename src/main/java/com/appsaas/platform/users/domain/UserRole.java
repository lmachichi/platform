package com.appsaas.platform.users.domain;

// ==========================================================
// 1. RÔLES DES UTILISATEURS
// ==========================================================

/**
 * Énumération des rôles disponibles dans Platform.
 *
 * OWNER       : propriétaire d'une entreprise.
 * ADMIN       : administrateur d'une entreprise.
 * USER        : utilisateur standard d'une entreprise.
 * SUPER_ADMIN : administrateur global de la plateforme.
 */
public enum UserRole {

    // Rôles liés à une entreprise (Tenant).

    OWNER,
    ADMIN,
    USER,

    // Rôle global : administration de toute la plateforme.
    // Il n'appartient à aucune entreprise.
    SUPER_ADMIN
}
