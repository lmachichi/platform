
package com.appsaas.platform.tenants.domain;

/**
 * Définit les différents statuts possibles
 * pour une entreprise inscrite sur la plateforme SaaS.
 */
public enum TenantStatus {

    // Entreprise active : accès autorisé.
    ACTIVE,

    // Entreprise suspendue temporairement.
    SUSPENDED,

    // Entreprise désactivée.
    INACTIVE
}
