
package com.appsaas.platform.auth.api;

// ==========================================================
// 1. IMPORTATIONS DE LA COUCHE APPLICATION
// ==========================================================

// AuthService contient la logique de vérification
// des identifiants de l'utilisateur.
import com.appsaas.platform.auth.application.AuthService;

// JwtService est responsable de la génération
// du token JWT après une authentification réussie.
import com.appsaas.platform.auth.application.JwtService;

// User représente l'utilisateur récupéré en base de données
// après la vérification de ses identifiants.
import com.appsaas.platform.users.domain.User;

// ==========================================================
// 2. IMPORTATIONS JAKARTA VALIDATION
// ==========================================================

// @Valid demande à Spring de vérifier les contraintes
// de validation définies dans LoginRequest.
//
// Exemple : email obligatoire, mot de passe obligatoire, etc.
import jakarta.validation.Valid;

// ==========================================================
// 3. IMPORTATIONS SPRING WEB
// ==========================================================

// ResponseEntity permet de contrôler la réponse HTTP retournée
// par notre contrôleur : statut, en-têtes et corps.
import org.springframework.http.ResponseEntity;

// @PostMapping associe une méthode Java à une requête HTTP POST.
import org.springframework.web.bind.annotation.PostMapping;

// @RequestBody indique que les données reçues dans le corps
// de la requête HTTP doivent être converties en objet Java.
import org.springframework.web.bind.annotation.RequestBody;

// @RequestMapping définit le chemin commun
// utilisé par toutes les routes de ce contrôleur.
import org.springframework.web.bind.annotation.RequestMapping;

// @RestController indique que cette classe est un contrôleur REST.
//
// Les objets retournés par ses méthodes sont automatiquement
// convertis en réponses HTTP, généralement au format JSON.
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;


/**
 * Contrôleur REST responsable des opérations d'authentification.
 *
 * Ce contrôleur appartient à la couche API.
 *
 * Son rôle est de recevoir les requêtes HTTP du client
 * et de communiquer avec les services de la couche Application.
 *
 * Il ne contient pas directement la logique métier :
 *
 * - AuthService vérifie les identifiants.
 * - JwtService génère le token JWT.
 *
 * Exemple :
 * POST /api/auth/login
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Connexion et émission du jeton d'accès JWT")
public class AuthController {

    // ==========================================================
    // 4. DÉPENDANCES DE LA CLASSE
    // ==========================================================

    // AuthService est responsable de la vérification
    // des informations de connexion.
    //
    // Il recherche l'utilisateur dans le Tenant concerné,
    // vérifie son statut et compare son mot de passe
    // avec le hash BCrypt enregistré en base de données.
    private final AuthService authService;

    // JwtService est responsable de la génération
    // et de la signature du token JWT.
    //
    // Il est appelé uniquement après une authentification réussie.
    private final JwtService jwtService;


    // ==========================================================
    // 5. CONSTRUCTEUR ET INJECTION DE DÉPENDANCES
    // ==========================================================

    /**
     * Constructeur du contrôleur.
     *
     * Spring utilise l'injection de dépendances par constructeur
     * pour fournir automatiquement les deux services nécessaires.
     *
     * @param authService service de vérification des identifiants
     * @param jwtService service de génération du token JWT
     */
    public AuthController(
            AuthService authService,
            JwtService jwtService
    ) {

        // Affecte le service reçu à l'attribut de la classe.
        //
        // this.authService représente l'attribut.
        // authService représente le paramètre du constructeur.
        this.authService = authService;

        // Affecte le service JWT reçu à l'attribut correspondant.
        this.jwtService = jwtService;
    }


    // ==========================================================
    // 6. ENDPOINT DE CONNEXION
    // ==========================================================

    /**
     * Authentifie un utilisateur et retourne son token JWT.
     *
     * URL :
     * POST /api/auth/login
     *
     * Cette méthode réalise trois opérations principales :
     *
     * 1. Vérifier les identifiants avec AuthService.
     * 2. Générer un JWT avec JwtService.
     * 3. Retourner le token au client.
     *
     * @param request objet contenant les informations de connexion
     * @return réponse HTTP contenant le token JWT
     */
    @PostMapping("/login")
    @Operation(summary = "Se connecter", description = "Authentifie l'adresse e-mail et le mot de passe. Le comportement actuel recherche l'e-mail à l'échelle de la plateforme (sans identifiant de tenant dans la requête) et refuse les comptes non actifs. Retourne un JWT Bearer valable 900 secondes.")
    @ApiResponse(responseCode = "200", description = "Connexion réussie ; réponse contenant accessToken, tokenType et expiresIn.")
    @ApiResponse(responseCode = "400", description = "Corps JSON invalide ou contraintes de validation non respectées.")
    @ApiResponse(responseCode = "401", description = "Identifiants incorrects ou compte inactif.")
    public ResponseEntity<LoginResponse> login(

            // @Valid déclenche la validation des champs
            // définis dans la classe LoginRequest.
            //
            // @RequestBody indique que Spring doit lire
            // le JSON envoyé dans le corps de la requête HTTP
            // et le convertir en objet LoginRequest.
            //
            // Exemple de JSON :
            //
            // {
            //   "tenantId": "uuid-de-l-entreprise",
            //   "email": "user@email.com",
            //   "password": "mot-de-passe"
            // }
            @Valid @RequestBody LoginRequest request
    ) {

        // ------------------------------------------------------
        // ÉTAPE 1 : VÉRIFIER LES IDENTIFIANTS
        // ------------------------------------------------------

        // Exemple de JSON :
        //
        // {
        //   "email": "owner@entreprise.com",
        //   "password": "mot-de-passe"// }


        User user = authService.authenticate(
                request.getEmail(),
                request.getPassword()
        );


        // ------------------------------------------------------
        // ÉTAPE 2 : GÉNÉRER LE TOKEN JWT
        // ------------------------------------------------------

        // Appelle JwtService pour générer un token
        // correspondant à l'utilisateur authentifié.
        //
        // Le token contient notamment :
        //
        // - L'identifiant de l'utilisateur (sub).
        // - L'identifiant de son Tenant (tenantId).
        // - Son adresse email.
        // - Sa date de création (iat).
        // - Sa date d'expiration (exp).
        //
        // Le token est signé avec l'algorithme HS256.
        String token = jwtService.generateToken(user);


        // ------------------------------------------------------
        // ÉTAPE 3 : CONSTRUIRE LA RÉPONSE DE CONNEXION
        // ------------------------------------------------------

        // LoginResponse est un DTO (Data Transfer Object).
        //
        // Son rôle est de définir les informations
        // que notre API souhaite transmettre au client.
        //
        // Paramètre 1 : token JWT généré.
        // Paramètre 2 : type d'authentification, ici Bearer.
        // Paramètre 3 : durée de validité en secondes.
        //
        // 900 secondes correspondent à 15 minutes.
        //
        // Cette valeur doit rester cohérente avec la durée
        // d'expiration définie dans JwtService.
        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                900
        );


        // ------------------------------------------------------
        // ÉTAPE 4 : RETOURNER LA RÉPONSE HTTP
        // ------------------------------------------------------

        // ResponseEntity.ok() construit une réponse HTTP 200 OK.
        //
        // Le DTO LoginResponse est placé dans le corps
        // de la réponse et sera converti automatiquement en JSON.
        //
        // Le client reçoit ainsi le token et peut l'utiliser
        // pour authentifier ses prochaines requêtes.
        return ResponseEntity.ok(response);
    }
}
