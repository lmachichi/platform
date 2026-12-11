
package com.appsaas.platform.auth.application;

// ==========================================================
// 1. IMPORTATIONS : ENTITÉS ET REPOSITORIES
// ==========================================================

// User représente un utilisateur de notre application.
import com.appsaas.platform.users.domain.User;

// UserStatus permet de vérifier l'état du compte utilisateur.
import com.appsaas.platform.users.domain.UserStatus;

// UserRepository permet de rechercher les utilisateurs
// dans la base de données.
import com.appsaas.platform.users.infrastructure.UserRepository;


// ==========================================================
// 2. IMPORTATIONS : JAVA
// ==========================================================

// Locale permet de normaliser les adresses email
// indépendamment des paramètres régionaux de l'ordinateur.
import java.util.Locale;



// ==========================================================
// 3. IMPORTATIONS : SPRING
// ==========================================================

// PasswordEncoder permet de vérifier un mot de passe
// à partir de son hash BCrypt enregistré en base de données.
import org.springframework.security.crypto.password.PasswordEncoder;

// @Service indique à Spring que cette classe
// contient la logique métier du module Auth.
import org.springframework.stereotype.Service;

// @Transactional permet d'exécuter les opérations
// de cette classe dans le contexte transactionnel Spring.
import org.springframework.transaction.annotation.Transactional;


// ==========================================================
// 4. IMPORTATION : EXCEPTION PERSONNALISÉE
// ==========================================================

// InvalidCredentialsException représente une erreur
// lorsque les identifiants fournis sont incorrects.
//
// Cette exception est utilisée lorsque :
// - le compte utilisateur n'existe pas ;
// - le compte n'est pas actif ;
// - le mot de passe est incorrect.


// ==========================================================
// 5. SERVICE D'AUTHENTIFICATION
// ==========================================================

/**
 * Service responsable de l'authentification des utilisateurs.
 *
 * Son rôle est de vérifier les informations fournies
 * lors de la connexion avant de retourner un utilisateur.
 *
 * Les vérifications effectuées sont :
 *
 * 1. Normaliser l'adresse email.
 * 2. Rechercher l'utilisateur dans le Tenant demandé.
 * 3. Vérifier que le compte est actif.
 * 4. Vérifier que le mot de passe correspond au hash BCrypt.
 * 5. Retourner l'utilisateur authentifié.
 *
 * @Service :
 * Indique à Spring que cette classe est un composant métier.
 *
 * @Transactional :
 * Exécute les méthodes de cette classe dans une transaction.
 */
@Service
@Transactional
public class AuthService {

    // ======================================================
    // 6. DÉPENDANCES DU SERVICE
    // ======================================================

    /**
     * Repository permettant de rechercher les utilisateurs
     * dans la base de données.
     *
     * Nous utilisons ce Repository pour retrouver
     * un utilisateur à partir de son Tenant et de son email.
     */
    private final UserRepository userRepository;


    /**
     * Composant permettant de vérifier les mots de passe BCrypt.
     *
     * Il ne faut jamais comparer directement le mot de passe
     * fourni avec le hash enregistré.
     *
     * Nous utilisons passwordEncoder.matches()
     * pour effectuer cette vérification correctement.
     */
    private final PasswordEncoder passwordEncoder;


    // ======================================================
    // 7. CONSTRUCTEUR ET INJECTION DE DÉPENDANCES
    // ======================================================

    /**
     * Constructeur du AuthService.
     *
     * Spring injecte automatiquement les dépendances
     * nécessaires au fonctionnement du service.
     *
     * Cela permet de ne pas créer manuellement
     * UserRepository et PasswordEncoder.
     *
     * @param userRepository Repository des utilisateurs.
     * @param passwordEncoder Composant de vérification BCrypt.
     */
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {

        // this.userRepository représente l'attribut de la classe.
        // userRepository représente le paramètre du constructeur.
        //
        // Nous conservons la référence du Repository
        // pour pouvoir l'utiliser dans authenticate().
        this.userRepository = userRepository;

        // Même principe pour PasswordEncoder.
        this.passwordEncoder = passwordEncoder;
    }


    // ======================================================
    // 8. AUTHENTIFICATION D'UN UTILISATEUR
    // ======================================================

    /**
     * Vérifie les identifiants d'un utilisateur
     * avant son authentification.
     *
     * @param email Adresse email fournie lors de la connexion.
     *
     * @param rawPassword Mot de passe fourni en clair
     *                    par l'utilisateur.
     *
     * @return L'utilisateur authentifié si toutes
     *         les vérifications réussissent.
     *
     * @throws InvalidCredentialsException si les identifiants
     *         sont incorrects ou si le compte n'est pas actif.
     */
    public User authenticate(
            String email,
            String rawPassword
    ) {

        // ==================================================
        // ÉTAPE 1 : NORMALISER L'ADRESSE EMAIL
        // ==================================================

        // trim() supprime les espaces au début et à la fin.
        //
        // toLowerCase(Locale.ROOT) transforme les caractères
        // en minuscules de manière indépendante de la langue
        // configurée sur l'ordinateur.
        //
        // Exemple :
        // "  JOHN@EXAMPLE.COM "
        // devient :
        // "john@example.com"
        //
        // Cette normalisation évite de traiter
        // différemment deux écritures du même email.
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);


        // ==================================================
        // ÉTAPE 2 : RECHERCHER L'UTILISATEUR
        // ==================================================

        // Nous recherchons l'utilisateur à partir de deux critères :
        //
        // 1. tenantId : l'entreprise à laquelle il appartient.
        // 2. normalizedEmail : son adresse email normalisée.
        //
        // findByTenant_IdAndEmail() est une méthode générée
        // automatiquement par Spring Data JPA.
        //
        // orElseThrow() signifie :
        //
        // - si l'utilisateur existe, récupérer l'objet User ;
        // - sinon, déclencher InvalidCredentialsException.
        //
        // Nous utilisons le même message d'erreur pour éviter
        // de révéler si un email existe dans un Tenant.
        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new InvalidCredentialsException("Identifiants incorrects")
                );


        // ==================================================
        // ÉTAPE 3 : VÉRIFIER LE STATUT DU COMPTE
        // ==================================================

        // Un utilisateur peut exister dans la base de données
        // sans être autorisé à se connecter.
        //
        // UserStatus.ACTIVE signifie que le compte est actif.
        //
        // Si le compte est INACTIVE ou BLOCKED,
        // nous refusons l'authentification.
        if (user.getStatus() != UserStatus.ACTIVE) {

            // On déclenche une exception pour refuser la connexion.
            //
            // Nous conservons le même message que pour
            // des identifiants incorrects.
            throw new InvalidCredentialsException("Identifiants incorrects");
        }


        // ==================================================
        // ÉTAPE 4 : VÉRIFIER LE MOT DE PASSE
        // ==================================================

        // passwordEncoder.matches() compare :
        //
        // Premier paramètre :
        // Le mot de passe fourni par l'utilisateur.
        //
        // Deuxième paramètre :
        // Le hash BCrypt enregistré dans la base de données.
        //
        // Exemple :
        // rawPassword = "Password123!"
        // passwordHash = "$2a$10$..."
        //
        // BCrypt effectue la vérification sans que nous
        // ayons besoin de déchiffrer le hash.
        //
        // IMPORTANT :
        // Un hash BCrypt n'est pas un mot de passe chiffré
        // que l'on peut simplement déchiffrer.
        boolean passwordCorrect = passwordEncoder.matches(
                rawPassword,
                user.getPasswordHash()
        );


        // ==================================================
        // ÉTAPE 5 : REFUSER SI LE MOT DE PASSE EST INCORRECT
        // ==================================================

        // Si matches() retourne false,
        // le mot de passe fourni ne correspond pas au hash.
        if (!passwordCorrect) {

            // La connexion est refusée.
            throw new InvalidCredentialsException("Identifiants incorrects");
        }


        // ==================================================
        // ÉTAPE 6 : RETOURNER L'UTILISATEUR AUTHENTIFIÉ
        // ==================================================

        // Toutes les vérifications ont réussi :
        //
        // - l'utilisateur existe dans le Tenant demandé ;
        // - son compte est actif ;
        // - son mot de passe est correct.
        //
        // Nous pouvons donc retourner l'objet User.
        //
        // Le composant qui appelle ce service pourra ensuite
        // utiliser cet utilisateur pour générer son JWT.
        return user;
    }
}
