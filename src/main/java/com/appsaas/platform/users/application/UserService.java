
package com.appsaas.platform.users.application;

// Entités et repositories
import com.appsaas.platform.tenants.domain.Tenant;
import com.appsaas.platform.tenants.infrastructure.TenantRepository;
import com.appsaas.platform.users.domain.User;
import com.appsaas.platform.users.domain.UserRole;
import com.appsaas.platform.users.infrastructure.UserRepository;

// Sécurité
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

// Spring
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Java
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import jakarta.persistence.EntityNotFoundException;

/**
 * Service applicatif qui crée des utilisateurs et liste ceux d’un tenant.
 * Il impose les permissions OWNER/ADMIN, l’unicité globale des e-mails
 * et le hachage des mots de passe avant persistance.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    // Injection des dépendances par constructeur.
    public UserService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crée un utilisateur dans un Tenant.
     *
     * creatorRole : rôle de la personne qui effectue la création.
     * requestedRole : rôle demandé pour le nouvel utilisateur.
     */
    @Transactional
    public User createUser(
            UUID tenantId,
            String name,
            String email,
            String rawPassword,
            UserRole requestedRole,
            UserRole creatorRole
    ) {

        // 1. Vérifier que le Tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Tenant introuvable")
                );

        // 2. Si aucun rôle n'est fourni, utiliser USER par défaut.
        UserRole finalRole = requestedRole == null
                ? UserRole.USER
                : requestedRole;

        // 3. Interdire la création d'un OWNER.
        // Le premier OWNER est créé lors de l'inscription du Tenant.
        if (finalRole == UserRole.OWNER) {
            throw new AccessDeniedException(
                    "La création d'un OWNER n'est pas autorisée"
            );
        }

        // 4. Appliquer les règles de création selon le rôle du créateur.
        if (creatorRole == UserRole.ADMIN) {

            // Un ADMIN peut uniquement créer un USER.
            if (finalRole != UserRole.USER) {
                throw new AccessDeniedException(
                        "Un ADMIN peut uniquement créer un USER"
                );
            }

        } else if (creatorRole == UserRole.OWNER) {

            // Un OWNER peut créer USER ou ADMIN.
            if (finalRole != UserRole.USER
                    && finalRole != UserRole.ADMIN) {
                throw new AccessDeniedException(
                        "Rôle demandé non autorisé"
                );
            }

        } else {

            // USER ou rôle inconnu : aucune création autorisée.
            throw new AccessDeniedException(
                    "Vous n'avez pas la permission de créer un utilisateur"
            );
        }

        // 5. Normaliser l'adresse e-mail.
        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        // 6. Vérifier que l'e-mail n'existe pas déjà dans ce Tenant.
        // 6. Vérifier que l'email n'existe pas déjà sur la plateforme.
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        // 7. Hasher le mot de passe.
        String passwordHash = passwordEncoder.encode(rawPassword);

        // 8. Construire le nouvel utilisateur.
        User user = new User(
                tenant,
                name,
                normalizedEmail,
                passwordHash,
                finalRole
        );

        // 9. Enregistrer l'utilisateur.
        return userRepository.save(user);
    }

    /**
     * Récupère les utilisateurs d'un Tenant.
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByTenant(UUID tenantId) {

        // Vérifier que le Tenant existe.
        tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Tenant introuvable")
                );

        return userRepository.findAllByTenant_Id(tenantId);
    }
}
