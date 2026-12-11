
package com.appsaas.platform.users.api;

// DTO et entités
import com.appsaas.platform.users.domain.User;
import com.appsaas.platform.users.domain.UserRole;

// Service
import com.appsaas.platform.users.application.UserService;

// Validation et HTTP
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Sécurité
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

// Java
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * Routes tenant-scoped de création et de consultation des utilisateurs.
 * Le contrôleur vérifie le rôle et l’égalité du tenant du JWT avec le chemin,
 * puis délègue les règles de création au service applicatif.
 */
@RestController
@RequestMapping("/api/tenants/{tenantId}/users")
@Tag(name = "Utilisateurs du tenant", description = "Gestion tenant-scoped des comptes par OWNER et ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Créer un utilisateur dans le Tenant.
     *
     * OWNER : peut créer USER et ADMIN.
     * ADMIN : peut créer uniquement USER.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Créer un utilisateur", description = "Le JWT doit contenir le même tenantId que le chemin. OWNER peut créer ADMIN ou USER ; ADMIN peut créer uniquement USER. Le rôle par défaut est USER. OWNER et SUPER_ADMIN ne peuvent pas être créés par cette route. L'e-mail doit être unique sur la plateforme.")
    @ApiResponse(responseCode = "201", description = "Utilisateur créé ; aucun mot de passe ni hash n'est renvoyé.")
    @ApiResponse(responseCode = "400", description = "Données invalides ou e-mail déjà utilisé.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle insuffisant, rôle de création non autorisé ou tenantId du JWT différent du chemin.")
    @ApiResponse(responseCode = "404", description = "Tenant introuvable.")
    public UserResponse createUser(
            @PathVariable UUID tenantId,
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {

        // Récupérer le JWT authentifié.
        Jwt jwt = (Jwt) authentication.getPrincipal();

        // Vérifier que le Tenant demandé correspond au JWT.
        verifyTenantAccess(tenantId, jwt);

        // Extraire le rôle du créateur depuis le JWT.
        UserRole creatorRole = extractUserRole(jwt);

        // Créer l'utilisateur en appliquant les règles RBAC.
        User user = userService.createUser(
                tenantId,
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getRole(),
                creatorRole
        );

        // Construire la réponse publique.
        return toUserResponse(user);
    }

    /**
     * Consulter les utilisateurs du Tenant.
     *
     * OWNER et ADMIN uniquement.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @Operation(summary = "Lister les utilisateurs du tenant", description = "Retourne les utilisateurs du tenant du chemin. L'accès est réservé à OWNER et ADMIN et le tenantId doit correspondre à celui du JWT. Une liste vide est retournée si le tenant ne contient aucun utilisateur.")
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs, sans mot de passe ni hash.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, invalide ou expiré.")
    @ApiResponse(responseCode = "403", description = "Rôle insuffisant ou tenantId du JWT différent du chemin.")
    @ApiResponse(responseCode = "404", description = "Tenant introuvable.")
    public List<UserResponse> getUsers(
            @PathVariable UUID tenantId,
            Authentication authentication
    ) {

        // Récupérer le JWT authentifié.
        Jwt jwt = (Jwt) authentication.getPrincipal();

        // Vérifier l'isolation entre les Tenants.
        verifyTenantAccess(tenantId, jwt);

        // Récupérer et transformer les utilisateurs.
        return userService.getUsersByTenant(tenantId)
                .stream()
                .map(this::toUserResponse)
                .toList();
    }

    /**
     * Vérifie que l'utilisateur appartient au Tenant demandé.
     */
    private void verifyTenantAccess(UUID tenantId, Jwt jwt) {

        String tenantIdClaim = jwt.getClaimAsString("tenantId");

        if (tenantIdClaim == null
                || !tenantId.toString().equals(tenantIdClaim)) {

            throw new AccessDeniedException(
                    "Accès interdit à ce Tenant"
            );
        }
    }

    /**
     * Récupère le rôle du créateur depuis le JWT.
     */
    private UserRole extractUserRole(Jwt jwt) {

        String roleClaim = jwt.getClaimAsString("role");

        try {
            if (roleClaim == null || roleClaim.isBlank()) {
                throw new IllegalArgumentException("Rôle absent");
            }

            return UserRole.valueOf(roleClaim);

        } catch (IllegalArgumentException exception) {

            throw new AccessDeniedException(
                    "Rôle utilisateur invalide ou absent"
            );
        }
    }

    /**
     * Transforme une entité User en UserResponse.
     *
     * Le mot de passe et son hash ne sont jamais exposés.
     */
    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getTenant().getId(),
                user.getTenant().getName(),
                user.getName(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
