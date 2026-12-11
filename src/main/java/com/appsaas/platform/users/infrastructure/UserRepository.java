
package com.appsaas.platform.users.infrastructure;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

// Importe l'entité User.
// Ce Repository va manipuler les objets de cette classe
// pour effectuer des opérations dans la table users.
import com.appsaas.platform.users.domain.User;

// JpaRepository fournit automatiquement les opérations CRUD.
//
// CRUD signifie :
// Create : créer un enregistrement.
// Read   : lire un enregistrement.
// Update : modifier un enregistrement.
// Delete : supprimer un enregistrement.
//
// Spring Data JPA génère automatiquement l'implémentation
// de cette interface au démarrage de l'application.
import org.springframework.data.jpa.repository.JpaRepository;

// List représente une collection contenant plusieurs éléments.
// Ici, elle permet de retourner plusieurs utilisateurs.
import java.util.List;

// Optional représente une valeur qui peut être présente
// ou absente.
//
// Il permet de gérer proprement les résultats d'une recherche
// sans devoir retourner directement null.
import java.util.Optional;

// UUID représente l'identifiant unique de type UUID
// utilisé pour identifier chaque utilisateur.
import java.util.UUID;

import com.appsaas.platform.users.domain.UserRole;

/**
 * Repository responsable de l'accès aux données des utilisateurs.
 *
 * Cette interface appartient à la couche Infrastructure.
 *
 * Son rôle est de communiquer avec la base de données
 * grâce à Spring Data JPA.
 *
 * Elle permet notamment :
 * - d'enregistrer des utilisateurs ;
 * - de rechercher des utilisateurs ;
 * - de vérifier l'existence d'une adresse email ;
 * - de récupérer les utilisateurs d'un Tenant.
 *
 * Nous n'avons pas besoin d'écrire manuellement
 * les requêtes SQL classiques pour ces opérations.
 *
 * Spring Data JPA génère automatiquement les requêtes
 * à partir du nom des méthodes.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    // ==========================================================
    // 2. HÉRITAGE DE JPAREPOSITORY
    // ==========================================================

    // JpaRepository<User, UUID> signifie :
    //
    // User :
    // L'entité Java que ce Repository va gérer.
    //
    // UUID :
    // Le type de la clé primaire de cette entité.
    //
    // Grâce à cet héritage, nous disposons automatiquement
    // de plusieurs méthodes sans devoir les programmer.
    //
    // Exemples :
    //
    // save(user)       : enregistrer un utilisateur.
    // findById(id)     : rechercher par identifiant.
    // findAll()        : récupérer tous les utilisateurs.
    // deleteById(id)   : supprimer par identifiant.
    //
    // IMPORTANT :
    // Nous déclarons une interface et non une classe.
    // Spring Data JPA crée automatiquement son implémentation
    // pendant le démarrage de l'application.

    // ==========================================================
    // 3. VÉRIFIER SI UN EMAIL EXISTE DANS UN TENANT
    // ==========================================================

    /**
     * Vérifie si un utilisateur possède déjà une adresse email
     * dans un Tenant précis.
     *
     * @param tenantId identifiant UUID de l'entreprise.
     * @param email    adresse email à vérifier.
     *
     * @return true si l'email existe dans ce Tenant ;
     *         false si aucun utilisateur ne possède cet email.
     *
     * Cette méthode est notamment utilisée par UserService
     * avant de créer un nouvel utilisateur.
     *
     * Elle évite d'avoir deux utilisateurs avec le même email
     * dans une même entreprise.
     */
    boolean existsByTenant_IdAndEmail(UUID tenantId, String email);

    // ==========================================================
    // 4. RECHERCHER UN UTILISATEUR PAR EMAIL ET TENANT
    // ==========================================================

    /**
     * Recherche un utilisateur à partir de son adresse email
     * dans un Tenant précis.
     *
     * Cette méthode est notamment utilisée par AuthService
     * lors de la connexion d'un utilisateur.
     *
     * @param tenantId identifiant UUID de l'entreprise.
     * @param email    adresse email recherchée.
     *
     * @return Optional contenant l'utilisateur s'il existe,
     *         ou Optional.empty() si aucun utilisateur n'est trouvé.
     *
     * Pourquoi utiliser Optional<User> ?
     *
     * Parce qu'une recherche peut produire deux résultats :
     *
     * CAS 1 : l'utilisateur existe.
     * Optional contient l'objet User.
     *
     * CAS 2 : l'utilisateur n'existe pas.
     * Optional est vide (Optional.empty()).
     *
     * Cela permet de gérer proprement l'absence d'un utilisateur
     * sans retourner directement null.
     *
     * Explication du nom de la méthode :
     *
     * findBy :
     * Demande une recherche.
     *
     * Tenant_Id :
     * Utilise l'identifiant du Tenant associé à User.
     *
     * And :
     * Ajoute une deuxième condition.
     *
     * Email :
     * Recherche l'adresse email correspondante.
     */
    Optional<User> findByTenant_IdAndEmail(UUID tenantId, String email);

    // ==========================================================
    // 5. RÉCUPÉRER TOUS LES UTILISATEURS D'UN TENANT
    // ==========================================================

    /**
     * Récupère tous les utilisateurs appartenant à un Tenant précis.
     *
     * Cette méthode permet de respecter l'isolation multi-tenant :
     * une entreprise récupère uniquement ses propres utilisateurs.
     *
     * @param tenantId identifiant UUID de l'entreprise recherchée.
     *
     * @return liste des utilisateurs associés à ce Tenant.
     *
     * Explication du nom de la méthode :
     *
     * findAllBy :
     * Rechercher tous les enregistrements correspondant
     * à une condition.
     *
     * Tenant :
     * Parcourir la relation entre User et Tenant.
     *
     * Id :
     * Utiliser l'identifiant du Tenant.
     *
     * Spring Data JPA comprend le nom de la méthode
     * et construit automatiquement la requête nécessaire.
     *
     * Si aucun utilisateur n'est trouvé,
     * une liste vide est retournée.
     *
     * La méthode ne retourne pas null.
     */
    List<User> findAllByTenant_Id(UUID tenantId);


    // Vérifie si un email existe déjà,
// indépendamment du Tenant.
    boolean existsByEmail(String email);

    // Recherche un utilisateur à partir de son email.
    Optional<User> findByEmail(String email);

    // Vérifie si un utilisateur possède un rôle précis.
    boolean existsByRole(UserRole role);

}
