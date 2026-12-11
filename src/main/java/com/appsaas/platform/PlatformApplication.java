package com.appsaas.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d’entrée Spring Boot qui démarre l’application Platform.
 */
@SpringBootApplication
public class PlatformApplication {

    /**
     * Démarre le contexte Spring Boot avec les arguments du processus.
     *
     * @param args arguments transmis au lancement.
     */
    public static void main(String[] args) {
        SpringApplication.run(PlatformApplication.class, args);
    }

}
