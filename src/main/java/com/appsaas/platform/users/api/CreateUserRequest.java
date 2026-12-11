
package com.appsaas.platform.users.api;

import com.appsaas.platform.users.domain.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO utilisé pour recevoir les données de création
 * d'un utilisateur.
 *
 * Le rôle demandé est facultatif.
 * Si aucun rôle n'est fourni, USER sera attribué.
 *
 * Le UserService vérifiera ensuite si le rôle demandé
 * est autorisé pour l'utilisateur connecté.
 */
public class CreateUserRequest {

    // ======================================================
    // 1. NOM
    // ======================================================

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 150, message = "Le nom ne peut pas dépasser 150 caractères")
    @Schema(description = "Nom du compte", example = "Alex Démo")
    private String name;

    // ======================================================
    // 2. EMAIL
    // ======================================================

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'adresse email est invalide")
    @Size(max = 180, message = "L'email ne peut pas dépasser 180 caractères")
    @Schema(description = "Adresse e-mail unique sur la plateforme", example = "alex@example.test")
    private String email;

    // ======================================================
    // 3. MOT DE PASSE
    // ======================================================

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(
            min = 8,
            max = 72,
            message = "Le mot de passe doit contenir entre 8 et 72 caractères"
    )
    @Schema(description = "Mot de passe fictif de 8 à 72 caractères", example = "ExempleFictif-2026")
    private String password;

    // ======================================================
    // 4. RÔLE DEMANDÉ
    // ======================================================

    // Si le client ne fournit aucun rôle,
    // USER sera attribué par défaut.
    @Schema(description = "Rôle demandé ; ses valeurs restent limitées par le rôle du créateur. Par défaut USER.", example = "USER", allowableValues = {"ADMIN", "USER"})
    private UserRole role = UserRole.USER;

    // ======================================================
    // 5. CONSTRUCTEURS
    // ======================================================

    public CreateUserRequest() {
    }

    // Constructeur conservé pour les tests existants.
    public CreateUserRequest(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Constructeur permettant également de préciser le rôle.
    public CreateUserRequest(
            String name,
            String email,
            String password,
            UserRole role
    ) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // ======================================================
    // 6. GETTERS
    // ======================================================

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }
}
