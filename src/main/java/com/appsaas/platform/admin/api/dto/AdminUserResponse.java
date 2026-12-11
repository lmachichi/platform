
package com.appsaas.platform.admin.api.dto;

// Identifiant unique de l'utilisateur.
import java.util.UUID;

// Rôle de l'utilisateur : OWNER, ADMIN, USER ou SUPER_ADMIN.
import com.appsaas.platform.users.domain.UserRole;

// Statut du compte : ACTIVE, BLOCKED ou INACTIVE.
import com.appsaas.platform.users.domain.UserStatus;

/**
 * DTO utilisé par le module Admin.
 *
 * Il représente les informations d'un utilisateur
 * que le SUPER_ADMIN est autorisé à consulter.
 *
 * IMPORTANT :
 * Ce DTO ne contient jamais le passwordHash.
 */
public class AdminUserResponse {

    // Identifiant unique de l'utilisateur.
    private UUID id;

    // Nom de l'utilisateur.
    private String name;

    // Adresse email de l'utilisateur.
    private String email;

    // Rôle attribué à l'utilisateur.
    private UserRole role;

    // Statut actuel du compte.
    private UserStatus status;

    /**
     * Constructeur permettant de créer le DTO.
     *
     * Les paramètres reçus servent à initialiser
     * les cinq informations à transmettre.
     */
    public AdminUserResponse(
            UUID id,
            String name,
            String email,
            UserRole role,
            UserStatus status
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    // Retourne l'identifiant.
    public UUID getId() {
        return id;
    }

    // Retourne le nom.
    public String getName() {
        return name;
    }

    // Retourne l'adresse email.
    public String getEmail() {
        return email;
    }

    // Retourne le rôle.
    public UserRole getRole() {
        return role;
    }

    // Retourne le statut.
    public UserStatus getStatus() {
        return status;
    }
}
