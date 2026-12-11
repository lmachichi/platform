package com.appsaas.platform.projects.api;

import com.appsaas.platform.projects.application.ProjectService;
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

/** API CRUD globale des projets, strictement réservée à SUPER_ADMIN. */
@RestController
@RequestMapping("/api/admin/projects")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Projets", description = "CRUD global des projets de la plateforme, réservé à SUPER_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class ProjectAdminController {

    private final ProjectService projectService;

    /** Injecte le service des projets. */
    public ProjectAdminController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** Liste tous les projets, sans filtrage par tenant. */
    @GetMapping
    @Operation(summary = "Lister les projets", description = "Retourne tous les projets de la plateforme. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des projets, éventuellement vide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Le rôle du jeton n’est pas SUPER_ADMIN.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public List<ProjectResponse> getAll() {
        return projectService.getAll();
    }

    /** Recherche un projet global par UUID. */
    @GetMapping("/{projectId}")
    @Operation(summary = "Consulter un projet", description = "Recherche un projet global par UUID. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Projet trouvé.")
    @ApiResponse(responseCode = "400", description = "Le paramètre projectId n’est pas un UUID valide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Le rôle du jeton n’est pas SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Projet introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ProjectResponse getById(@PathVariable UUID projectId) {
        return projectService.getById(projectId);
    }

    /** Crée un projet global. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un projet", description = "Crée un projet sans tenant associé. Le nom est obligatoire et limité à 150 caractères ; la description est facultative. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "201", description = "Projet créé.")
    @ApiResponse(responseCode = "400", description = "Nom absent ou supérieur à 150 caractères.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Le rôle du jeton n’est pas SUPER_ADMIN.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
        return projectService.create(request);
    }

    /** Remplace le nom et la description d’un projet existant. */
    @PutMapping("/{projectId}")
    @Operation(summary = "Modifier un projet", description = "Remplace le nom et la description. L’UUID et la date de création sont conservés. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Projet mis à jour.")
    @ApiResponse(responseCode = "400", description = "Nom absent ou supérieur à 150 caractères, ou projectId invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Le rôle du jeton n’est pas SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Projet introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ProjectResponse update(
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectRequest request
    ) {
        return projectService.update(projectId, request);
    }

    /** Supprime définitivement un projet existant. */
    @DeleteMapping("/{projectId}")
    @Operation(summary = "Supprimer un projet", description = "Supprime définitivement le projet. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "204", description = "Projet supprimé.")
    @ApiResponse(responseCode = "400", description = "Le paramètre projectId n’est pas un UUID valide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Le rôle du jeton n’est pas SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Projet introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ResponseEntity<Void> delete(@PathVariable UUID projectId) {
        projectService.delete(projectId);
        return ResponseEntity.noContent().build();
    }
}
