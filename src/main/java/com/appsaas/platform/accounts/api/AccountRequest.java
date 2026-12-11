package com.appsaas.platform.accounts.api;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.AccessMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

/** Champs reçus pour créer ou modifier un compte; le mot de passe est requis à la création. */
public class AccountRequest {
    @NotBlank(message = "Le nom du compte est obligatoire.")
    @Size(max = 150, message = "Le nom du compte ne peut pas dépasser 150 caractères.")
    @Schema(description = "Nom obligatoire du compte, 150 caractères maximum.", example = "Compte Démo")
    private String name;

    @NotBlank(message = "L’identifiant du compte est obligatoire.")
    @Size(max = 180, message = "L’identifiant ne peut pas dépasser 180 caractères.")
    @Schema(description = "Identifiant de connexion requis, 180 caractères maximum.", example = "compte.demo")
    private String identifier;

    @Size(max = 72, message = "Le mot de passe ne peut pas dépasser 72 caractères.")
    @Pattern(regexp = "^$|^.{8,72}$", message = "Le mot de passe doit être vide ou comporter de 8 à 72 caractères.")
    @Schema(description = "Mot de passe en clair uniquement pour la requête. Requis à la création; facultatif lors d’une modification pour conserver le mot de passe existant.", example = "ExempleFictif-2026", format = "password", accessMode = AccessMode.WRITE_ONLY)
    private String password;

    @NotNull(message = "Le site du compte est obligatoire.")
    @Schema(description = "UUID du site auquel appartient ce compte.", example = "44444444-4444-4444-8444-444444444444")
    private UUID websiteId;

    /** @return nom. */
    public String getName() { return name; }
    /** @param name nom. */
    public void setName(String name) { this.name = name; }
    /** @return identifiant reçu. */
    public String getIdentifier() { return identifier; }
    /** @param identifier identifiant reçu. */
    public void setIdentifier(String identifier) { this.identifier = identifier; }
    /** @return mot de passe reçu, éventuellement absent en modification. */
    public String getPassword() { return password; }
    /** @param password mot de passe reçu. */
    public void setPassword(String password) { this.password = password; }
    /** @return UUID du site. */
    public UUID getWebsiteId() { return websiteId; }
    /** @param websiteId UUID du site. */
    public void setWebsiteId(UUID websiteId) { this.websiteId = websiteId; }
}
