
package com.appsaas.platform.admin.api.dto;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// UUID représente l'identifiant unique d'un Tenant.
import java.util.UUID;

// LocalDateTime représente une date et une heure.
import java.time.LocalDateTime;

// Importe les statuts possibles d'un Tenant.
import com.appsaas.platform.tenants.domain.TenantStatus;


// ==========================================================
// 2. DTO DE RÉPONSE
// ==========================================================

/*
 * AdminTenantResponse est un DTO.
 *
 * Son rôle est de transporter les informations d'un Tenant
 * vers l'API d'administration globale.
 *
 * Nous ne retournons pas directement l'entité Tenant.
 */
/**
 * DTO exposant l’identifiant, le nom, la date de création et le statut d’un tenant
 * aux routes d’administration.
 */
public class AdminTenantResponse {

    // ======================================================
    // 3. ATTRIBUTS
    // ======================================================

    // Identifiant unique de l'entreprise.
    private UUID id;

    // Nom de l'entreprise.
    private String name;

    // Date et heure de création de l'entreprise.
    private LocalDateTime createdAt;

    // Statut actuel de l'entreprise.
    private TenantStatus status;


    // ======================================================
    // 4. CONSTRUCTEUR
    // ======================================================

    /*
     * Le constructeur reçoit les quatre informations
     * nécessaires pour créer le DTO.
     */
    public AdminTenantResponse(
            UUID id,
            String name,
            LocalDateTime createdAt,
            TenantStatus status
    ) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.status = status;
    }


    // ======================================================
    // 5. GETTERS
    // ======================================================

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Retourne le statut de l'entreprise.
    public TenantStatus getStatus() {
        return status;
    }
}
