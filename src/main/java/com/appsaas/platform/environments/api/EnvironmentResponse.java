package com.appsaas.platform.environments.api;

import com.appsaas.platform.environments.domain.Environment;
import java.time.LocalDateTime;
import java.util.UUID;

/** Métadonnées uniquement; aucun secret ni texte chiffré n’est exposé ici. */
public record EnvironmentResponse(
        UUID id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime lastModifiedAt,
        LocalDateTime deletedAt,
        boolean secretsAvailable
) {
    public EnvironmentResponse(Environment environment) {
        this(environment.getId(), environment.getName(), environment.getDescription(),
                environment.getCreatedAt(), environment.getLastModifiedAt(), environment.getDeletedAt(),
                environment.getPasswordCiphertext() != null && !environment.getPasswordCiphertext().isBlank());
    }
}
