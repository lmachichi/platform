package com.appsaas.platform.projects.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Projet global de la plateforme, sans association à un tenant.
 * Une instance correspond à une ligne de la table {@code projects}.
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Constructeur requis par JPA. */
    protected Project() {
    }

    /**
     * Crée un projet et fixe sa date de création.
     *
     * @param name nom du projet.
     * @param description description facultative.
     */
    public Project(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    /** Remplace le nom et la description du projet. */
    public void updateDetails(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /** @return identifiant UUID du projet. */
    public UUID getId() { return id; }

    /** @return nom du projet. */
    public String getName() { return name; }

    /** @return description, ou {@code null} si elle est absente. */
    public String getDescription() { return description; }

    /** @return date et heure de création. */
    public LocalDateTime getCreatedAt() { return createdAt; }
}
