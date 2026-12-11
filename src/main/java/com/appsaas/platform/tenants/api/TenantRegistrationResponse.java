
package com.appsaas.platform.tenants.api;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaas.platform.users.domain.UserRole;
import com.appsaas.platform.users.domain.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO retourné après l'inscription d'une entreprise.
 *
 * Il contient les informations du Tenant et de son premier
 * utilisateur propriétaire.
 *
 * IMPORTANT :
 * Ce DTO ne contient jamais le mot de passe ni son hash.
 */
public class TenantRegistrationResponse {

    // Identifiant de l'entreprise créée.
    private final UUID tenantId;

    // Nom de l'entreprise.
    private final String tenantName;

    // Identifiant du propriétaire.
    private final UUID ownerId;

    // Nom du propriétaire.
    private final String ownerName;

    // Email du propriétaire.
    private final String ownerEmail;

    // Statut du compte propriétaire.
    private final UserStatus ownerStatus;

    // Rôle attribué au propriétaire.
    private final UserRole ownerRole;

    // Date de création du compte propriétaire.
    private final LocalDateTime ownerCreatedAt;

    // ==========================================================
    // 2. CONSTRUCTEUR
    // ==========================================================

    public TenantRegistrationResponse(
            UUID tenantId,
            String tenantName,
            UUID ownerId,
            String ownerName,
            String ownerEmail,
            UserStatus ownerStatus,
            UserRole ownerRole,
            LocalDateTime ownerCreatedAt
    ) {
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.ownerEmail = ownerEmail;
        this.ownerStatus = ownerStatus;
        this.ownerRole = ownerRole;
        this.ownerCreatedAt = ownerCreatedAt;
    }

    // ==========================================================
    // 3. GETTERS
    // ==========================================================

    public UUID getTenantId() {
        return tenantId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public UserStatus getOwnerStatus() {
        return ownerStatus;
    }

    public UserRole getOwnerRole() {
        return ownerRole;
    }

    public LocalDateTime getOwnerCreatedAt() {
        return ownerCreatedAt;
    }
}
