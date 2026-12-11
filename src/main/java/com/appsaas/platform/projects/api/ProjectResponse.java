package com.appsaas.platform.projects.api;

import com.appsaas.platform.projects.domain.Project;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

/** Représentation publique d’un projet retournée par l’API. */
public class ProjectResponse {

    @Schema(example = "33333333-3333-4333-8333-333333333333")
    private final UUID id;
    @Schema(example = "Programme Horizon")
    private final String name;
    @Schema(example = "Coordination des initiatives de la plateforme.")
    private final String description;
    @Schema(example = "2026-01-15T10:30:00")
    private final LocalDateTime createdAt;

    /** Construit la réponse à partir de l’entité persistée. */
    public ProjectResponse(Project project) {
        this.id = project.getId();
        this.name = project.getName();
        this.description = project.getDescription();
        this.createdAt = project.getCreatedAt();
    }

    /** @return identifiant UUID. */
    public UUID getId() { return id; }

    /** @return nom du projet. */
    public String getName() { return name; }

    /** @return description, éventuellement {@code null}. */
    public String getDescription() { return description; }

    /** @return date et heure de création. */
    public LocalDateTime getCreatedAt() { return createdAt; }
}
