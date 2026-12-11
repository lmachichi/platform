package com.appsaas.platform.projects.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Données reçues pour créer ou remplacer un projet. */
public class ProjectRequest {

    @NotBlank(message = "Le nom du projet est obligatoire.")
    @Size(max = 150, message = "Le nom du projet ne peut pas dépasser 150 caractères.")
    @Schema(description = "Nom du projet, obligatoire et limité à 150 caractères.", example = "Programme Horizon")
    private String name;

    @Schema(description = "Description facultative du projet.", example = "Coordination des initiatives de la plateforme.")
    private String description;

    /** Constructeur requis pour la désérialisation JSON. */
    public ProjectRequest() {
    }

    /** @return nom reçu. */
    public String getName() { return name; }

    /** @param name nom reçu. */
    public void setName(String name) { this.name = name; }

    /** @return description reçue, éventuellement absente. */
    public String getDescription() { return description; }

    /** @param description description reçue. */
    public void setDescription(String description) { this.description = description; }
}
