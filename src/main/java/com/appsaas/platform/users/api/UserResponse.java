
package com.appsaas.platform.users.api;

// Importe l'énumération qui représente l'état du compte utilisateur.
import com.appsaas.platform.users.domain.UserStatus;

// LocalDateTime permet de représenter une date et une heure.
import java.time.LocalDateTime;

// UUID représente un identifiant unique.
import java.util.UUID;

/**
 * DTO (Data Transfer Object) utilisé pour retourner
 * les informations publiques d'un utilisateur au client.
 *
 * Cette classe représente la réponse envoyée par notre API
 * après une opération concernant un utilisateur.
 *
 * Exemple :
 * - Création d'un utilisateur.
 * - Récupération des utilisateurs d'un Tenant.
 *
 * IMPORTANT :
 * Nous utilisons UserResponse au lieu de retourner directement
 * l'entité User afin de contrôler les informations exposées.
 *
 * Par exemple, le mot de passe et son hash BCrypt
 * ne doivent jamais être envoyés au client.
 */
public class UserResponse {

    // ==========================================================
    // 1. INFORMATIONS DE L'UTILISATEUR
    // ==========================================================

    // Identifiant UUID unique de l'utilisateur.
    private UUID id;

    // Identifiant UUID du Tenant auquel appartient l'utilisateur.
    private UUID tenantId;

    // Nom de l'entreprise à laquelle appartient l'utilisateur.
    private String tenantName;

    // Nom de l'utilisateur.
    private String name;

    // Adresse email de l'utilisateur.
    private String email;

    // État actuel du compte utilisateur.
    //
    // UserStatus est une énumération qui peut contenir :
    // ACTIVE, INACTIVE ou BLOCKED.
    private UserStatus status;

    // Date et heure auxquelles le compte utilisateur a été créé.
    private LocalDateTime createdAt;

    // ==========================================================
    // 2. CONSTRUCTEUR
    // ==========================================================

    /**
     * Constructeur permettant de créer une réponse utilisateur
     * avec toutes les informations publiques nécessaires.
     *
     * Exemple :
     *
     * UserResponse response = new UserResponse(
     *     user.getId(),
     *     user.getTenant().getId(),
     *     user.getTenant().getName(),
     *     user.getName(),
     *     user.getEmail(),
     *     user.getStatus(),
     *     user.getCreatedAt()
     * );
     *
     * Les valeurs sont généralement récupérées depuis l'entité User.
     *
     * @param id identifiant de l'utilisateur.
     * @param tenantId identifiant du Tenant.
     * @param tenantName nom du Tenant.
     * @param name nom de l'utilisateur.
     * @param email adresse email de l'utilisateur.
     * @param status état du compte utilisateur.
     * @param createdAt date de création du compte.
     */
    public UserResponse(
            UUID id,
            UUID tenantId,
            String tenantName,
            String name,
            String email,
            UserStatus status,
            LocalDateTime createdAt
    ) {

        // this.id désigne l'attribut de cette classe.
        // id désigne le paramètre reçu par le constructeur.
        this.id = id;

        // Affecte l'identifiant du Tenant à la réponse.
        this.tenantId = tenantId;

        // Affecte le nom du Tenant à la réponse.
        this.tenantName = tenantName;

        // Affecte le nom de l'utilisateur à la réponse.
        this.name = name;

        // Affecte l'adresse email à la réponse.
        this.email = email;

        // Affecte le statut du compte à la réponse.
        this.status = status;

        // Affecte la date de création à la réponse.
        this.createdAt = createdAt;
    }

    // ==========================================================
    // 3. GETTERS
    // ==========================================================

    /**
     * Retourne l'identifiant de l'utilisateur.
     *
     * @return UUID de l'utilisateur.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Retourne l'identifiant du Tenant.
     *
     * @return UUID du Tenant.
     */
    public UUID getTenantId() {
        return tenantId;
    }

    /**
     * Retourne le nom du Tenant.
     *
     * @return nom de l'entreprise.
     */
    public String getTenantName() {
        return tenantName;
    }

    /**
     * Retourne le nom de l'utilisateur.
     *
     * @return nom de l'utilisateur.
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne l'adresse email de l'utilisateur.
     *
     * @return adresse email.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Retourne le statut du compte utilisateur.
     *
     * @return statut ACTIVE, INACTIVE ou BLOCKED.
     */
    public UserStatus getStatus() {
        return status;
    }

    /**
     * Retourne la date et l'heure de création du compte.
     *
     * @return date et heure de création.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
