package com.appsaas.platform.environments.api;

import com.appsaas.platform.environments.application.EnvironmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** CRUD des environnements, exclusivement accessible au SUPER_ADMIN. */
@RestController
@RequestMapping("/api/admin/environments")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Environnements", description = "Configuration chiffrée, réservée à SUPER_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class EnvironmentAdminController {
    private final EnvironmentService service;

    public EnvironmentAdminController(EnvironmentService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Lister les environnements", description = "Les métadonnées uniquement sont renvoyées; les secrets ne sont jamais inclus.")
    public List<EnvironmentResponse> getAll(@RequestParam(defaultValue = "false") boolean includeDeleted) {
        return service.getAll(includeDeleted);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un environnement", description = "Retourne ses métadonnées sans secret.")
    public EnvironmentResponse getById(@PathVariable UUID id) { return service.getById(id); }

    @PostMapping("/{id}/reveal")
    @Operation(summary = "Afficher les valeurs secrètes", description = "Déchiffre les variables après demande explicite du SUPER_ADMIN. La réponse est no-store.")
    public ResponseEntity<Map<String, String>> reveal(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.reveal(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un environnement", description = "Chiffre toutes les variables et ne stocke leur texte clair que dans la requête en mémoire.")
    public EnvironmentResponse create(@Valid @RequestBody EnvironmentRequest request) { return service.create(request); }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un environnement", description = "Les valeurs secrètes laissées vides conservent leur valeur existante; toute la charge utile est rechiffrée.")
    public EnvironmentResponse update(@PathVariable UUID id, @Valid @RequestBody EnvironmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un environnement", description = "Effectue une suppression logique en renseignant deletedAt.")
    public void delete(@PathVariable UUID id) { service.delete(id); }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restaurer un environnement supprimé")
    public EnvironmentResponse restore(@PathVariable UUID id) { return service.restore(id); }
}
