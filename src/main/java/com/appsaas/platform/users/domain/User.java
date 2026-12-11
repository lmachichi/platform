
package com.appsaas.platform.users.domain;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaas.platform.tenants.domain.Tenant;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité User (Utilisateur).
 *
 * Représente un utilisateur de Platform.
 * Chaque utilisateur appartient obligatoirement à un Tenant.
 */
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_email",
                        columnNames = {"email"}
                )
        }
)
public class User {

    // ==========================================================
    // 2. IDENTIFIANT
    // ==========================================================

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // ==========================================================
    // 3. RELATION AVEC TENANT
    // ==========================================================

    // Un utilisateur peut appartenir à une entreprise.
// SUPER_ADMIN n'appartient à aucune entreprise.
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "tenant_id", nullable = true)
    private Tenant tenant;

    // ==========================================================
    // 4. INFORMATIONS PERSONNELLES
    // ==========================================================

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 180)
    private String email;

    // ==========================================================
    // 5. MOT DE PASSE
    // ==========================================================

    // Stocke uniquement le hash BCrypt.
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // ==========================================================
    // 6. STATUT DU COMPTE
    // ==========================================================

    // Définit l'état du compte :
    // ACTIVE, INACTIVE ou BLOCKED.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    // ==========================================================
    // 7. RÔLE DE L'UTILISATEUR
    // ==========================================================

    // Définit les permissions de l'utilisateur :
    // OWNER, ADMIN ou USER.
    //
    // EnumType.STRING enregistre le nom du rôle en texte
    // dans la base de données.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    // ==========================================================
    // 8. DATE DE CRÉATION
    // ==========================================================

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ==========================================================
    // 9. CONSTRUCTEUR UTILISÉ PAR JPA
    // ==========================================================

    // Hibernate utilise ce constructeur pour reconstruire
    // les objets User depuis la base de données.
    protected User() {
    }

    // ==========================================================
    // 10. CONSTRUCTEUR POUR CRÉER UN UTILISATEUR
    // ==========================================================

    /**
     * Crée un nouvel utilisateur.
     *
     * Le rôle est fourni par le service métier.
     * Il ne doit pas être choisi librement par le client
     * lors de l'inscription publique.
     *
     * @param tenant       Entreprise de l'utilisateur.
     * @param name         Nom de l'utilisateur.
     * @param email        Adresse email.
     * @param passwordHash Hash BCrypt du mot de passe.
     * @param role         Rôle de l'utilisateur.
     */
    public User(
            Tenant tenant,
            String name,
            String email,
            String passwordHash,
            UserRole role
    ) {

        if (role != UserRole.SUPER_ADMIN && tenant == null) {
            throw new IllegalArgumentException(
                    "Un utilisateur standard doit appartenir à un Tenant."
            );
        }

        if (role == UserRole.SUPER_ADMIN && tenant != null) {
            throw new IllegalArgumentException(
                    "Un SUPER_ADMIN ne peut pas appartenir à un Tenant."
            );
        }

        this.tenant = tenant;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;

        // Tout nouveau compte est actif par défaut.
        this.status = UserStatus.ACTIVE;

        // Le rôle est attribué par notre application.
        this.role = role;

        // Date et heure de création du compte.
        this.createdAt = LocalDateTime.now();
    }

    // ==========================================================
    // 11. GETTERS
    // ==========================================================

    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }

    // Retourne le rôle de l'utilisateur.
    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // À ne jamais exposer dans une réponse REST publique.
    public String getPasswordHash() {
        return passwordHash;
    }
}
