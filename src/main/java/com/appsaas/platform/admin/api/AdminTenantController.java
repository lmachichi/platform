
package com.appsaas.platform.admin.api;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaas.platform.admin.application.AdminTenantService;

import com.appsaas.platform.admin.api.dto.AdminTenantResponse;
import com.appsaas.platform.admin.api.dto.AdminUserResponse;
import com.appsaas.platform.admin.api.dto.UpdateTenantStatusRequest;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;


// ==========================================================
// 2. CONTRÔLEUR D'ADMINISTRATION
// ==========================================================

/**
 * Routes d’administration globale des tenants et utilisateurs. Chaque opération
 * exige SUPER_ADMIN et travaille à l’échelle de la plateforme.
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administration plateforme", description = "Consultation transversale des tenants et utilisateurs, réservée au SUPER_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class AdminTenantController {

    // ======================================================
    // 3. DÉPENDANCE SERVICE
    // ======================================================

    private final AdminTenantService adminTenantService;


    // ======================================================
    // 4. CONSTRUCTEUR
    // ======================================================

    public AdminTenantController(AdminTenantService adminTenantService) {
        this.adminTenantService = adminTenantService;
    }


    // ======================================================
    // 5. RÉCUPÉRER TOUS LES TENANTS
    // ======================================================

    /**
     * GET /api/admin/tenants
     * Récupère toutes les entreprises de la plateforme.
     */
    @GetMapping("/tenants")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Lister tous les tenants", description = "Portée globale plateforme ; aucun filtrage de tenant n'est appliqué. Réservé au rôle SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des tenants, éventuellement vide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    public List<AdminTenantResponse> getAllTenants() {

        return adminTenantService.getAllTenants();
    }


    // ======================================================
    // 6. RÉCUPÉRER UN TENANT PAR SON ID
    // ======================================================

    /**
     * GET /api/admin/tenants/{tenantId}
     * Récupère les informations d'une entreprise précise.
     */
    @GetMapping("/tenants/{tenantId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Consulter un tenant", description = "Consultation globale par UUID ; réservée à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Tenant trouvé.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Tenant introuvable.")
    public AdminTenantResponse getTenantById(
            @PathVariable UUID tenantId
    ) {

        return adminTenantService.getTenantById(tenantId);
    }


    // ======================================================
    // 7. MODIFIER LE STATUT D'UN TENANT
    // ======================================================

    /**
     * PATCH /api/admin/tenants/{tenantId}/status
     * Modifie le statut d'une entreprise.
     */
    @PatchMapping("/tenants/{tenantId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Modifier le statut d'un tenant", description = "Portée globale plateforme, réservée à SUPER_ADMIN. Le statut doit être ACTIVE, SUSPENDED ou INACTIVE.")
    @ApiResponse(responseCode = "200", description = "Tenant modifié et retourné.")
    @ApiResponse(responseCode = "400", description = "Statut absent ou invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Tenant introuvable.")
    public AdminTenantResponse updateTenantStatus(
            @PathVariable UUID tenantId,
            @Valid @RequestBody UpdateTenantStatusRequest request
    ) {

        return adminTenantService.updateTenantStatus(
                tenantId,
                request.getStatus()
        );
    }


    // ======================================================
    // 8. RÉCUPÉRER LES UTILISATEURS D'UN TENANT
    // ======================================================

    @GetMapping("/tenants/{tenantId}/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Lister les utilisateurs d'un tenant", description = "Consultation globale par tenantId. Cette route ne vérifie pas l'existence préalable du tenant et peut retourner une liste vide. Réservée à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs, éventuellement vide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    public List<AdminUserResponse> getUsersByTenantId(
            @PathVariable UUID tenantId
    ) {

        return adminTenantService.getUsersByTenantId(tenantId);
    }


    // ======================================================
    // 9. RÉCUPÉRER UN UTILISATEUR PAR SON IDENTIFIANT
    // ======================================================

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Consulter un utilisateur", description = "Recherche globale par UUID, sans restriction tenant. Le hash du mot de passe n'est pas exposé. Réservée à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Utilisateur trouvé.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable.")
    public AdminUserResponse getUserById(
            @PathVariable UUID userId
    ) {

        return adminTenantService.getUserById(userId);
    }
}
