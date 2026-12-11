
package com.appsaas.platform.tenants.api;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// Service responsable de la gestion des entreprises
// et du processus d'inscription.
import com.appsaas.platform.tenants.application.TenantService;

// DTO contenant les données d'inscription.
import com.appsaas.platform.tenants.api.CreateTenantRequest;

// DTO qui sera retourné au client.
// Nous le créerons à l'étape suivante.
import com.appsaas.platform.tenants.api.TenantRegistrationResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

// ==========================================================
// 2. CONTRÔLEUR REST
// ==========================================================

/**
 * Controller REST responsable des endpoints HTTP des Tenants.
 *
 * Son rôle est de :
 * 1. Recevoir les requêtes HTTP.
 * 2. Récupérer les données envoyées par le client.
 * 3. Déclencher leur validation.
 * 4. Transmettre les données au TenantService.
 * 5. Retourner une réponse HTTP.
 *
 * La logique métier reste dans le Service.
 */
@RestController
@RequestMapping("/api/tenants")
@Tag(name = "Tenants", description = "Inscription publique d'une entreprise et de son propriétaire")
public class TenantController {

    // ==========================================================
    // 3. DÉPENDANCE TENANT SERVICE
    // ==========================================================

    // private : accessible uniquement dans cette classe.
    //
    // final : la référence ne pourra pas être remplacée
    // après son initialisation dans le constructeur.
    private final TenantService tenantService;

    // ==========================================================
    // 4. CONSTRUCTEUR ET INJECTION DE DÉPENDANCES
    // ==========================================================

    /**
     * Spring injecte automatiquement TenantService.
     *
     * @param tenantService service responsable des Tenants.
     */
    public TenantController(TenantService tenantService) {

        // Conserve la référence du Service.
        this.tenantService = tenantService;
    }

    // ==========================================================
    // 5. ENDPOINT : INSCRIPTION D'UN TENANT ET DE SON OWNER
    // ==========================================================

    /**
     * Inscrit une nouvelle entreprise et son premier utilisateur.
     *
     * Méthode HTTP : POST
     * URL : /api/tenants
     *
     * Le premier utilisateur recevra automatiquement
     * le rôle OWNER côté serveur.
     *
     * Le client ne peut pas choisir son propre rôle.
     *
     * @param request données de l'entreprise et du propriétaire.
     * @return réponse contenant les informations de l'inscription.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inscrire une entreprise", description = "Crée un tenant actif et son premier compte OWNER actif dans une transaction. Le mot de passe est haché avec BCrypt. L'adresse e-mail du propriétaire doit être unique sur la plateforme.")
    @ApiResponse(responseCode = "201", description = "Tenant et compte OWNER créés.")
    @ApiResponse(responseCode = "400", description = "Champs invalides ou adresse e-mail déjà utilisée.")
    @ApiResponse(responseCode = "409", description = "Conflit d'intégrité en base de données.")
    public TenantRegistrationResponse registerTenant(

            // Transforme le JSON reçu en objet Java.
            //
            // @Valid déclenche les validations de :
            // - name ;
            // - ownerName ;
            // - ownerEmail ;
            // - ownerPassword.
            @Valid @RequestBody CreateTenantRequest request

    ) {

        // Transmet les quatre informations au Service.
        //
        // Le Service sera responsable de :
        // 1. Créer le Tenant.
        // 2. Créer le premier utilisateur.
        // 3. Lui attribuer le rôle OWNER.
        // 4. Encoder son mot de passe avec BCrypt.
        // 5. Enregistrer les deux dans une seule transaction.
        //
        // Le Controller ne réalise aucune de ces opérations
        // directement.
        return tenantService.registerTenant(
                request.getName(),
                request.getOwnerName(),
                request.getOwnerEmail(),
                request.getOwnerPassword()
        );
    }
}
