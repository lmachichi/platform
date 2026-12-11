package com.appsaas.platform.accounts.api;

import com.appsaas.platform.accounts.application.AccountService;
import com.appsaas.platform.accounts.api.AccountPasswordResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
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

/** Routes CRUD des comptes globaux, accessibles uniquement au SUPER_ADMIN. */
@RestController
@RequestMapping("/api/admin/accounts")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Comptes", description = "CRUD global des comptes et leur site associé, réservé à SUPER_ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class AccountAdminController {
    private final AccountService accountService;

    /** Injecte le service des comptes. */
    public AccountAdminController(AccountService accountService) { this.accountService = accountService; }

    /** Liste les comptes et leur site. */
    @GetMapping
    @Operation(summary = "Lister les comptes", description = "Liste les comptes globaux sans exposer leur mot de passe ni autre secret. passwordAvailable indique seulement si une consultation explicite est possible.")
    @ApiResponse(responseCode = "200", description = "Liste éventuellement vide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public List<AccountResponse> getAll() { return accountService.getAll(); }

    /** Recherche un compte par UUID. */
    @GetMapping("/{id}")
    @Operation(summary = "Consulter un compte", description = "Recherche un compte global par UUID sans exposer son mot de passe ni autre secret.")
    @ApiResponse(responseCode = "200", description = "Compte trouvé.")
    @ApiResponse(responseCode = "400", description = "UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Compte introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public AccountResponse getById(@PathVariable UUID id) { return accountService.getById(id); }

    /** Restitue le secret uniquement après une action explicite du SUPER_ADMIN. */
    @PostMapping("/{id}/reveal-password")
    @Operation(summary = "Afficher le mot de passe", description = "Action explicite et sensible, réservée au SUPER_ADMIN. Le client doit demander confirmation avant l’appel. La réponse porte Cache-Control: no-store.")
    @ApiResponse(responseCode = "200", description = "Mot de passe disponible, restitué en clair dans cette réponse uniquement.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Compte introuvable.")
    @ApiResponse(responseCode = "409", description = "Ancien compte BCrypt : son mot de passe doit être redéfini.")
    public ResponseEntity<AccountPasswordResponse> revealPassword(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(accountService.getPassword(id));
    }

    /** Crée un compte avec un site existant. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un compte", description = "Crée un compte avec nom, identifiant, mot de passe (8 à 72 caractères) et UUID d’un site existant. Le secret est chiffré avec AES-GCM en base et restitué uniquement au SUPER_ADMIN.")
    @ApiResponse(responseCode = "201", description = "Compte créé.")
    @ApiResponse(responseCode = "400", description = "Nom, identifiant, mot de passe ou websiteId invalide/absent.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Site introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public AccountResponse create(@Valid @RequestBody AccountRequest request) { return accountService.create(request); }

    /** Remplace le nom et le site du compte. */
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un compte", description = "Remplace le nom, l’identifiant et le site associé. Un mot de passe absent ou vide conserve la valeur chiffrée; un nouveau secret la remplace. Les dates sont mises à jour automatiquement. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "200", description = "Compte modifié.")
    @ApiResponse(responseCode = "400", description = "Nom, identifiant, mot de passe ou UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Compte ou site introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public AccountResponse update(@PathVariable UUID id, @Valid @RequestBody AccountRequest request) {
        return accountService.update(id, request);
    }

    /** Supprime définitivement un compte. */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un compte", description = "Supprime définitivement le compte. Réservé à SUPER_ADMIN.")
    @ApiResponse(responseCode = "204", description = "Compte supprimé.")
    @ApiResponse(responseCode = "400", description = "UUID invalide.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle différent de SUPER_ADMIN.")
    @ApiResponse(responseCode = "404", description = "Compte introuvable.")
    @ApiResponse(responseCode = "500", description = "Erreur interne inattendue.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
