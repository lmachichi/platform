
package com.appsaas.platform.admin.application;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaas.platform.admin.api.dto.AdminTenantResponse;

import com.appsaas.platform.tenants.domain.Tenant;
import com.appsaas.platform.tenants.infrastructure.TenantRepository;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

import com.appsaas.platform.admin.api.dto.AdminUserResponse;
import com.appsaas.platform.users.domain.User;

import com.appsaas.platform.users.infrastructure.UserRepository;
import com.appsaas.platform.tenants.domain.TenantStatus;


// ==========================================================
// 2. SERVICE D'ADMINISTRATION GLOBALE
// ==========================================================

/**
 * Service de consultation et de mise à jour globale des tenants et utilisateurs.
 * Les contrôles d’accès SUPER_ADMIN sont portés par le contrôleur et Spring Security.
 */
@Service
public class AdminTenantService {

    // ======================================================
    // 3. DÉPENDANCE
    // ======================================================

    private final TenantRepository tenantRepository;

    private final UserRepository userRepository;


    // ======================================================
    // 4. CONSTRUCTEUR
    // ======================================================

    public AdminTenantService(
            TenantRepository tenantRepository,
            UserRepository userRepository
    ) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
    }


    // ======================================================
    // 5. RÉCUPÉRER TOUS LES TENANTS
    // ======================================================

    /**
     * Charge tous les tenants sans filtrage, puis les convertit en DTO.
     *
     * @return liste des tenants de la plateforme, éventuellement vide.
     */
    public List<AdminTenantResponse> getAllTenants() {

        List<Tenant> tenants = tenantRepository.findAll();

        return tenants.stream()
                .map(this::toResponse)
                .toList();
    }


    // ======================================================
    // 6. RÉCUPÉRER UN TENANT PAR SON ID
    // ======================================================

    /**
     * Recherche un tenant globalement par identifiant.
     *
     * @param tenantId identifiant du tenant recherché.
     * @return représentation API du tenant.
     * @throws EntityNotFoundException si aucun tenant ne porte cet identifiant.
     */
    public AdminTenantResponse getTenantById(UUID tenantId) {

        // Étape 1 : rechercher le Tenant dans MySQL.
        Tenant tenant = tenantRepository.findById(tenantId)

                // Étape 2 : si le Tenant n'existe pas,
                // déclencher une exception correspondant au 404.
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tenant introuvable : " + tenantId
                ));

        // Étape 3 : transformer l'entité en DTO.
        return toResponse(tenant);
    }


    /**
     * Remplace le statut du tenant et enregistre la modification.
     * Aucune transition particulière entre statuts n’est imposée ici.
     *
     * @param tenantId identifiant du tenant ciblé.
     * @param status nouveau statut.
     * @return représentation mise à jour du tenant.
     * @throws EntityNotFoundException si le tenant est absent.
     */
    public AdminTenantResponse updateTenantStatus(UUID tenantId, TenantStatus status) {

        // 1. Rechercher l'entreprise dans la base de données.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tenant introuvable : " + tenantId
                ));

        // 2. Modifier le statut de l'entreprise.
        tenant.changeStatus(status);

        // 3. Enregistrer la modification.
        Tenant updatedTenant = tenantRepository.save(tenant);

        // 4. Convertir l'entité en DTO et retourner le résultat.
        return toResponse(updatedTenant);
    }


    // ======================================================
    // 7. TRANSFORMATION TENANT VERS DTO
    // ======================================================

    /**
     * Projette les champs publics du tenant dans sa réponse API.
     *
     * @param tenant entité à convertir.
     * @return DTO sans exposer l’entité JPA.
     */
    private AdminTenantResponse toResponse(Tenant tenant) {

        return new AdminTenantResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getCreatedAt(),
                tenant.getStatus()
        );
    }


    // ======================================================
    // 3. RÉCUPÉRER LES UTILISATEURS D'UN TENANT
    // ======================================================

    /**
     * Recherche les utilisateurs associés à un tenant et construit leurs DTO.
     * Cette méthode ne vérifie pas elle-même que le tenant existe.
     *
     * @param tenantId identifiant du tenant utilisé par la requête.
     * @return liste des utilisateurs correspondants, éventuellement vide.
     */
    public List<AdminUserResponse> getUsersByTenantId(UUID tenantId) {

        // 1. Récupérer les utilisateurs associés au Tenant.
        List<User> users =
                userRepository.findAllByTenant_Id(tenantId);

        // 2. Transformer chaque entité User en DTO.
        return users.stream()
                .map(user -> new AdminUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        user.getStatus()
                ))
                .toList();
    }



    // ======================================================
    // 4. RÉCUPÉRER UN UTILISATEUR PAR SON IDENTIFIANT
    // ======================================================

    /**
     * Recherche un utilisateur globalement et retourne les champs autorisés.
     *
     * @param userId identifiant de l’utilisateur recherché.
     * @return DTO sans mot de passe ni hash.
     * @throws EntityNotFoundException si aucun utilisateur ne porte cet identifiant.
     */
    public AdminUserResponse getUserById(UUID userId) {

        // 1. Rechercher l'utilisateur dans la base de données.
        User user = userRepository.findById(userId)

                // 2. Si l'utilisateur n'existe pas,
                // déclencher une exception qui donnera HTTP 404.
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Utilisateur introuvable."
                        )
                );

        // 3. Transformer l'entité User en DTO.
        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }


}
