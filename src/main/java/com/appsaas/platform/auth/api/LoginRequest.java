
package com.appsaas.platform.auth.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Corps de la requête de connexion. Le comportement courant identifie le compte
 * par adresse e-mail globale; cette requête ne comporte pas de tenantId.
 */
public class LoginRequest {

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "L'adresse email n'est pas valide.")
    @Size(max = 180, message = "L'email ne peut pas dépasser 180 caractères.")
    @Schema(description = "Adresse e-mail du compte. La recherche actuelle est globale à la plateforme.", example = "camille@example.test")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(max = 72, message = "Le mot de passe ne peut pas dépasser 72 caractères.")
    @Schema(description = "Mot de passe en clair du compte, transmis uniquement pour la connexion.", example = "ExempleFictif-2026")
    private String password;

    public LoginRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
