package com.appsaas.platform.websites.api;

import com.appsaas.platform.websites.application.WebsiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Routes CRUD des sites, accessibles uniquement au SUPER_ADMIN. */
@RestController
@RequestMapping("/api/admin/websites")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Sites", description = "CRUD global des sites, réservé à SUPER_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class WebsiteAdminController {
    private final WebsiteService websiteService;

    /** Injecte le service des sites. */
    public WebsiteAdminController(WebsiteService websiteService) { this.websiteService = websiteService; }

    /** Liste les sites globaux. */
    @GetMapping
    @Operation(summary = "Lister les sites", description = "Liste tous les sites de la plateforme. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste éventuellement vide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public List<WebsiteResponse> getAll() { return websiteService.getAll(); }

    /** Recherche un site par UUID. */
    @GetMapping("/{id}")
    @Operation(summary = "Consulter un site", description = "Recherche un site global par UUID. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Site trouvé.")
    @ApiResponse(responseCode = "400", description = "UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Site introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public WebsiteResponse getById(@PathVariable UUID id) { return websiteService.getById(id); }

    /** Crée un site. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un site", description = "Crée un site dont le nom est obligatoire (150 caractères maximum). Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "201", description = "Site créé.")
    @ApiResponse(responseCode = "400", description = "Nom invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public WebsiteResponse create(@Valid @RequestBody WebsiteRequest request) { return websiteService.create(request); }

    /** Remplace le nom d’un site. */
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un site", description = "Remplace le nom du site. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Site modifié.")
    @ApiResponse(responseCode = "400", description = "Nom ou UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Site introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public WebsiteResponse update(@PathVariable UUID id, @Valid @RequestBody WebsiteRequest request) {
        return websiteService.update(id, request);
    }

    /** Supprime un site sans compte associé. */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un site", description = "Supprime un site s’il n’est associé à aucun compte. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "204", description = "Site supprimé.")
    @ApiResponse(responseCode = "400", description = "UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Site introuvable.")
    @ApiResponse(responseCode = "409", description = "Le site est encore associé à un ou plusieurs comptes.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        websiteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
