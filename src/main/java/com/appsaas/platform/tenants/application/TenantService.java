
package com.appsaas.platform.tenants.application;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaas.platform.tenants.api.TenantRegistrationResponse;
import com.appsaas.platform.tenants.domain.Tenant;
import com.appsaas.platform.tenants.infrastructure.TenantRepository;

import com.appsaas.platform.users.domain.User;
import com.appsaas.platform.users.domain.UserRole;
import com.appsaas.platform.users.infrastructure.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

// ==========================================================
// 2. SERVICE RESPONSABLE DE LA GESTION DES TENANTS
// ==========================================================

/**
 * Service responsable de la logique métier des entreprises.
 *
 * Il permet notamment :
 * - de créer une entreprise ;
 * - d'inscrire une entreprise avec son premier propriétaire.
 *
 * Le Service communique avec les Repositories
 * pour enregistrer les données dans la base.
 */
@Service
@Transactional
public class TenantService {

    // ==========================================================
    // 3. DÉPENDANCES
    // ==========================================================

    // Repository permettant de gérer les entreprises.
    private final TenantRepository tenantRepository;

    // Repository permettant de gérer les utilisateurs.
    private final UserRepository userRepository;

    // Service permettant d'encoder les mots de passe avec BCrypt.
    private final PasswordEncoder passwordEncoder;

    // ==========================================================
    // 4. CONSTRUCTEUR ET INJECTION DE DÉPENDANCES
    // ==========================================================

    /**
     * Spring injecte automatiquement les trois dépendances.
     *
     * @param tenantRepository Repository des entreprises.
     * @param userRepository Repository des utilisateurs.
     * @param passwordEncoder Encodeur des mots de passe.
     */
    public TenantService(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================================
    // 5. CRÉATION SIMPLE D'UN TENANT
    // ==========================================================

    /**
     * Crée une entreprise sans créer de propriétaire.
     *
     * Cette méthode est conservée pour les usages existants.
     *
     * @param name Nom de l'entreprise.
     * @return Tenant enregistré.
     */
    public Tenant createTenant(String name) {

        // Supprime les espaces inutiles autour du nom.
        Tenant tenant = new Tenant(name.trim());

        // Enregistre l'entreprise dans la base de données.
        return tenantRepository.save(tenant);
    }

    // ==========================================================
    // 6. INSCRIPTION DU TENANT AVEC SON PREMIER OWNER
    // ==========================================================

    /**
     * Inscrit une nouvelle entreprise et crée automatiquement
     * son premier utilisateur avec le rôle OWNER.
     *
     * Les deux créations appartiennent à une seule transaction.
     *
     * Si la création de l'utilisateur échoue,
     * la création du Tenant est également annulée.
     *
     * @param tenantName Nom de l'entreprise.
     * @param ownerName Nom du propriétaire.
     * @param ownerEmail Email du propriétaire.
     * @param ownerPassword Mot de passe en clair reçu du client.
     * @return DTO contenant les informations de l'inscription.
     */
    public TenantRegistrationResponse registerTenant(
            String tenantName,
            String ownerName,
            String ownerEmail,
            String ownerPassword
    ) {

        // ------------------------------------------------------
        // ÉTAPE 1 : CRÉER LE TENANT
        // ------------------------------------------------------

        // Nettoie le nom de l'entreprise.
        Tenant tenant = new Tenant(tenantName.trim());

        // Enregistre le Tenant.
        //
        // save() retourne l'objet enregistré.
        // Nous utilisons cet objet pour associer le propriétaire.
        Tenant savedTenant = tenantRepository.save(tenant);

        // ------------------------------------------------------
        // ÉTAPE 2 : NORMALISER LES INFORMATIONS DU PROPRIÉTAIRE
        // ------------------------------------------------------

        // Supprime les espaces autour du nom.
        String normalizedName = ownerName.trim();

        // Supprime les espaces autour de l'email
        // et convertit les lettres en minuscules.
        //
        // Locale.ROOT garantit une conversion indépendante
        // de la langue configurée sur le serveur.
        String normalizedEmail = ownerEmail
                .trim()
                .toLowerCase(Locale.ROOT);

        // Vérifie si cet email est déjà utilisé
// par un utilisateur, quel que soit son Tenant.
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        // ------------------------------------------------------
        // ÉTAPE 3 : ENCODER LE MOT DE PASSE
        // ------------------------------------------------------

        // encode() transforme le mot de passe en hash BCrypt.
        //
        // Seul ce hash sera enregistré dans la base de données.
        // Le mot de passe original ne sera pas conservé.
        String passwordHash = passwordEncoder.encode(ownerPassword);

        // ------------------------------------------------------
        // ÉTAPE 4 : CRÉER LE PREMIER UTILISATEUR OWNER
        // ------------------------------------------------------

        // Construit le premier utilisateur de l'entreprise.
        //
        // UserRole.OWNER est imposé par le serveur.
        // Le client ne peut pas choisir ce rôle dans sa requête.
        User owner = new User(
                savedTenant,
                normalizedName,
                normalizedEmail,
                passwordHash,
                UserRole.OWNER
        );

        // ------------------------------------------------------
        // ÉTAPE 5 : ENREGISTRER LE PROPRIÉTAIRE
        // ------------------------------------------------------

        // Enregistre le propriétaire dans la table users.
        User savedOwner = userRepository.save(owner);

        // ------------------------------------------------------
        // ÉTAPE 6 : CONSTRUIRE LA RÉPONSE SÉCURISÉE
        // ------------------------------------------------------

        // Retourne uniquement les informations nécessaires
        // au client.
        //
        // Le mot de passe et son hash ne sont pas exposés.
        return new TenantRegistrationResponse(
                savedTenant.getId(),
                savedTenant.getName(),
                savedOwner.getId(),
                savedOwner.getName(),
                savedOwner.getEmail(),
                savedOwner.getStatus(),
                savedOwner.getRole(),
                savedOwner.getCreatedAt()
        );
    }
}
