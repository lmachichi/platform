package com.appsaas.platform.environments.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/** Environnement de déploiement; toutes ses valeurs de configuration sont chiffrées ensemble. */
@Entity
@Table(name = "environments")
public class Environment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Charge utile AES-GCM contenant toutes les valeurs de configuration, sans exception. */
    @Column(name = "password_ciphertext", columnDefinition = "LONGTEXT", nullable = false)
    private String passwordCiphertext;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime lastModifiedAt;

    private LocalDateTime deletedAt;

    protected Environment() { }

    public Environment(String name, String description, String passwordCiphertext) {
        this.name = name;
        this.description = description;
        this.passwordCiphertext = passwordCiphertext;
        this.createdAt = LocalDateTime.now();
        this.lastModifiedAt = this.createdAt;
    }

    public void update(String name, String description, String passwordCiphertext) {
        this.name = name;
        this.description = description;
        this.passwordCiphertext = passwordCiphertext;
        this.lastModifiedAt = LocalDateTime.now();
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
        this.lastModifiedAt = this.deletedAt;
    }

    public void restore() {
        this.deletedAt = null;
        this.lastModifiedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void initializeTimestamps() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (lastModifiedAt == null) lastModifiedAt = createdAt;
    }

    @PreUpdate
    protected void markModified() { lastModifiedAt = LocalDateTime.now(); }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPasswordCiphertext() { return passwordCiphertext; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
}
