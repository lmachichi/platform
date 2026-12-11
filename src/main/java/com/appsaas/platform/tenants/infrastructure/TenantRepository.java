
package com.appsaas.platform.tenants.infrastructure;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// Importe l'entité Tenant que ce Repository va manipuler.
import com.appsaas.platform.tenants.domain.Tenant;

// JpaRepository fournit automatiquement les opérations
// permettant de communiquer avec la base de données.
import org.springframework.data.jpa.repository.JpaRepository;

// UUID représente l'identifiant unique de chaque Tenant.
import java.util.UUID;


// ==========================================================
// 2. REPOSITORY : ACCÈS AUX DONNÉES DES TENANTS
// ==========================================================

/**
 * Repository responsable de l'accès aux données des Tenants.
 *
 * Cette interface appartient à la couche Infrastructure.
 *
 * Son rôle est de communiquer avec la base de données
 * pour enregistrer, rechercher, modifier et supprimer
 * des entreprises (Tenants).
 *
 * Nous utilisons Spring Data JPA pour éviter d'écrire
 * manuellement les requêtes SQL des opérations classiques.
 *
 * Spring génère automatiquement une implémentation
 * de cette interface au démarrage de l'application.
 *
 * Nous n'avons donc pas besoin de créer une classe
 * TenantRepositoryImpl.
 */
public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    // ======================================================
    // 3. HÉRITAGE DES MÉTHODES DE JAPREPOSITORY
    // ======================================================

    /*
     * En héritant de JpaRepository<Tenant, UUID>,
     * notre TenantRepository récupère automatiquement
     * plusieurs méthodes utiles.
     *
     * Tenant :
     * Indique que ce Repository travaille avec l'entité Tenant.
     *
     * UUID :
     * Indique que la clé primaire de Tenant est de type UUID.
     *
     * Voici quelques méthodes déjà disponibles :
     *
     * 1. save(tenant)
     *    Enregistre un nouveau Tenant ou met à jour
     *    un Tenant existant.
     *
     * 2. findById(id)
     *    Recherche un Tenant à partir de son identifiant.
     *    Retourne un Optional<Tenant>.
     *
     * 3. findAll()
     *    Récupère tous les Tenants enregistrés.
     *
     * 4. existsById(id)
     *    Vérifie si un Tenant existe avec cet identifiant.
     *
     * 5. deleteById(id)
     *    Supprime un Tenant à partir de son identifiant.
     *
     * 6. count()
     *    Retourne le nombre total de Tenants.
     *
     * Ces méthodes sont fournies automatiquement
     * par Spring Data JPA.
     *
     * IMPORTANT :
     *
     * JpaRepository est une interface.
     * Notre TenantRepository hérite de ses méthodes
     * grâce au mot-clé extends.
     *
     * Spring fournit ensuite l'implémentation nécessaire
     * pour exécuter les opérations sur la base de données.
     */
}
