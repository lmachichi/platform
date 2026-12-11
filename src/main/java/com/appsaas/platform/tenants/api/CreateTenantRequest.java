
package com.appsaas.platform.tenants.api;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// Annotations permettant de valider les données reçues.
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO (Data Transfer Object) utilisé lors de la création
 * d'un Tenant et de son premier utilisateur propriétaire.
 *
 * Ce DTO représente les données envoyées par le client
 * dans le corps de la requête HTTP POST /api/tenants.
 *
 * Il permet de séparer les données reçues par l'API
 * des entités utilisées pour communiquer avec la base de données.
 *
 * IMPORTANT :
 * Le client ne choisit jamais le rôle du premier utilisateur.
 * Le serveur lui attribuera automatiquement le rôle OWNER.
 */
public class CreateTenantRequest {

    // ==========================================================
    // 2. NOM DU TENANT
    // ==========================================================

    // Nom de l'entreprise.
    //
    // @NotBlank vérifie que ldeste nom :
    // - n'est pas null ;
    // - n'est pas vide ;
    // - ne contient pas uniquement des espaces.
    @NotBlank(message = "Le nom du Tenant est obligatoire")

    // Limite le nom à 150 caractères.
    @Size(max = 150, message = "Le nom ne peut pas dépasser 150 caractères")
    @Schema(description = "Nom de l’entreprise", example = "Société Démo")
    private String name;

    // ==========================================================
    // 3. NOM DU PREMIER UTILISATEUR (OWNER)
    // ==========================================================

    // Nom de la personne qui crée l'entreprise.
    @NotBlank(message = "Le nom du propriétaire est obligatoire")
    @Size(max = 150, message = "Le nom du propriétaire ne peut pas dépasser 150 caractères")
    @Schema(description = "Nom du premier propriétaire, qui recevra le rôle OWNER", example = "Camille Exemple")
    private String ownerName;

    // ==========================================================
    // 4. EMAIL DU PREMIER UTILISATEUR (OWNER)
    // ==========================================================

    // Adresse email du propriétaire.
    //
    // @Email vérifie que le format de l'adresse est valide.
    @NotBlank(message = "L'email du propriétaire est obligatoire")
    @Email(message = "L'adresse email du propriétaire est invalide")
    @Size(max = 180, message = "L'email ne peut pas dépasser 180 caractères")
    @Schema(description = "Adresse e-mail unique sur la plateforme", example = "camille@example.test")
    private String ownerEmail;

    // ==========================================================
    // 5. MOT DE PASSE DU PREMIER UTILISATEUR (OWNER)
    // ==========================================================

    // Mot de passe fourni par le propriétaire.
    //
    // Il sera ensuite encodé avec BCrypt dans le service.
    // Nous ne devons jamais enregistrer ce mot de passe
    // directement dans la base de données.
    @NotBlank(message = "Le mot de passe du propriétaire est obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
    @Schema(description = "Mot de passe fictif de 8 à 72 caractères", example = "ExempleFictif-2026")
    private String ownerPassword;

    // ==========================================================
    // 6. CONSTRUCTEUR SANS PARAMÈTRE
    // ==========================================================

    // Spring utilise ce constructeur pour créer un objet
    // CreateTenantRequest à partir des données JSON reçues.
    public CreateTenantRequest() {
    }

    // ==========================================================
    // 7. GETTERS
    // ==========================================================

    // Retourne le nom du Tenant.
    public String getName() {
        return name;
    }

    // Retourne le nom du propriétaire.
    public String getOwnerName() {
        return ownerName;
    }

    // Retourne l'email du propriétaire.
    public String getOwnerEmail() {
        return ownerEmail;
    }

    // Retourne le mot de passe reçu.
    //
    // Ce getter sert au service pour encoder le mot de passe.
    // Ne jamais retourner cette valeur dans une réponse API.
    public String getOwnerPassword() {
        return ownerPassword;
    }
}
