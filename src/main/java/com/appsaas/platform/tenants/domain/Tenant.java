
package com.appsaas.platform.tenants.domain;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// Importe les annotations JPA.
import jakarta.persistence.*;

// UUID représente un identifiant unique.
import java.util.UUID;

// LocalDateTime représente une date et une heure
// sans information de fuseau horaire.
import java.time.LocalDateTime;

import com.appsaas.platform.tenants.domain.TenantStatus;

// ==========================================================
// 2. ENTITÉ TENANT
// ==========================================================

/**
 * Entité représentant une entreprise inscrite
 * sur notre plateforme SaaS.
 *
 * Une instance de cette classe correspond à une ligne
 * dans la table "tenants" de la base de données.
 */
@Entity
@Table(name = "tenants")
public class Tenant {

    // ======================================================
    // 3. IDENTIFIANT
    // ======================================================

    // Clé primaire de la table.
    @Id

    // Génération automatique d'un UUID.
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    // ======================================================
    // 4. NOM DE L'ENTREPRISE
    // ======================================================

    // Nom de l'entreprise.
    // La colonne ne peut pas être NULL.
    @Column(nullable = false, length = 150)
    private String name;


    // ======================================================
    // 5. DATE DE CRÉATION
    // ======================================================

    /*
     * Date et heure de création du Tenant.
     *
     * LocalDateTime permet de représenter :
     * année, mois, jour, heure, minute, seconde.
     *
     * nullable = false :
     * Chaque Tenant doit obligatoirement avoir une date.
     *
     * updatable = false :
     * La date ne pourra pas être modifiée lors
     * d'une mise à jour du Tenant.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // ======================================================
// 6. STATUT DE L'ENTREPRISE
// ======================================================

    // Statut actuel du Tenant.
// ACTIVE, SUSPENDED ou INACTIVE.
//
// EnumType.STRING permet d'enregistrer le nom
// du statut dans MySQL plutôt que sa position numérique.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status = TenantStatus.ACTIVE;


    // ======================================================
    // 6. CONSTRUCTEUR SANS PARAMÈTRE
    // ======================================================

    /*
     * JPA utilise ce constructeur pour reconstruire
     * un objet Tenant depuis la base de données.
     */
    protected Tenant() {
    }


    // ======================================================
    // 7. CONSTRUCTEUR PRINCIPAL
    // ======================================================

    /**
     * Crée un nouveau Tenant.
     *
     * @param name nom de l'entreprise.
     */
    public Tenant(String name) {

        // Affecte le nom reçu à l'attribut name.
        this.name = name;

        // Enregistre automatiquement la date et l'heure actuelles.
        this.createdAt = LocalDateTime.now();
    }


    // ======================================================
    // 8. GETTERS
    // ======================================================

    // Retourne l'identifiant du Tenant.
    public UUID getId() {
        return id;
    }

    // Retourne le nom de l'entreprise.
    public String getName() {
        return name;
    }

    // Retourne la date et l'heure de création.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Retourne le statut actuel de l'entreprise.
    public TenantStatus getStatus() {
        return status;
    }

    /**
     * Modifie le statut de l'entreprise.
     *
     * @param status nouveau statut de l'entreprise.
     */
    public void changeStatus(TenantStatus status) {
        this.status = status;
    }
}
