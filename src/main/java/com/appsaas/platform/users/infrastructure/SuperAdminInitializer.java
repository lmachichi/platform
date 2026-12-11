
package com.appsaas.platform.users.infrastructure;

// Entité User.
import com.appsaas.platform.users.domain.User;

// Enumération des rôles.
import com.appsaas.platform.users.domain.UserRole;

// Spring Boot : interface exécutée au démarrage.
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

// Permet d'enregistrer cette classe comme composant Spring.
import org.springframework.stereotype.Component;

// Permet de récupérer les variables d'environnement.
import org.springframework.beans.factory.annotation.Value;

// Encodeur de mots de passe BCrypt déjà configuré.
import org.springframework.security.crypto.password.PasswordEncoder;

// Gestion des logs.
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initialise au démarrage un compte SUPER_ADMIN si les trois variables de
 * configuration sont présentes et si aucun compte de ce rôle n’existe.
 */
@Component
public class SuperAdminInitializer implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(SuperAdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Informations récupérées depuis les variables d'environnement.
    @Value("${SUPER_ADMIN_NAME:}")
    private String adminName;

    @Value("${SUPER_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${SUPER_ADMIN_PASSWORD:}")
    private String adminPassword;

    // Injection des dépendances par constructeur.
    public SuperAdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Cette méthode est exécutée automatiquement
    // au démarrage de Spring Boot.
    /**
     * Crée le compte SUPER_ADMIN initial si sa configuration est complète et qu’aucun
     * compte de ce rôle n’existe déjà.
     *
     * @param args arguments de démarrage fournis par Spring Boot.
     * @throws IllegalStateException si la configuration est partielle ou si l’e-mail
     *                                configuré est déjà utilisé.
     */
    @Override
    public void run(ApplicationArguments args) {

        // Si aucune variable n'est renseignée,
        // l'initialisation est ignorée.
        if (adminName.isBlank()
                && adminEmail.isBlank()
                && adminPassword.isBlank()) {

            log.info("Initialisation SUPER_ADMIN ignorée : variables absentes.");
            return;
        }

        // Si seulement certaines variables sont renseignées,
        // on arrête le démarrage pour éviter une configuration incomplète.
        if (adminName.isBlank()
                || adminEmail.isBlank()
                || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "Les trois variables SUPER_ADMIN doivent être renseignées."
            );
        }

        // Normalisation de l'adresse email.
        String normalizedEmail = adminEmail.trim().toLowerCase();

        // Vérifie si un SUPER_ADMIN existe déjà.
        if (userRepository.existsByRole(UserRole.SUPER_ADMIN)) {

            log.info("Un SUPER_ADMIN existe déjà. Aucun compte créé.");
            return;
        }

        // Vérifie si l'email est déjà utilisé par un autre compte.
        if (userRepository.existsByEmail(normalizedEmail)) {

            throw new IllegalStateException(
                    "L'email configuré pour SUPER_ADMIN est déjà utilisé."
            );
        }

        // Création du SUPER_ADMIN.
        // Tenant = null car il appartient à la plateforme,
        // et non à une entreprise.
        User superAdmin = new User(
                null,
                adminName.trim(),
                normalizedEmail,
                passwordEncoder.encode(adminPassword),
                UserRole.SUPER_ADMIN
        );

        // Enregistrement dans la base de données.
        userRepository.save(superAdmin);

        log.info("Le compte SUPER_ADMIN a été initialisé.");
    }
}
