package com.appsaas.platform.accounts.domain;

import com.appsaas.platform.websites.domain.Website;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/** Compte global avec identifiant, mot de passe chiffré, dates et un site obligatoire. */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    // Nullable pour préserver les comptes historiques pendant leur régularisation.
    @Column(length = 180)
    private String identifier;

    /** Hash BCrypt uniquement; le secret en clair n’est jamais conservé. */
    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    /** Secret chiffré avec AES-GCM; null pour les anciens comptes BCrypt à régulariser. */
    @Column(name = "password_ciphertext", columnDefinition = "TEXT")
    private String passwordCiphertext;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime lastModification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "website_id", nullable = false)
    private Website website;

    /** Constructeur requis par JPA. */
    protected Account() { }

    /** Crée un compte associé à un site. */
    public Account(String name, String identifier, String passwordCiphertext, Website website) {
        this.name = name;
        this.identifier = identifier;
        this.passwordCiphertext = passwordCiphertext;
        this.website = website;
        this.createdAt = LocalDateTime.now();
        this.lastModification = this.createdAt;
    }

    /** Remplace les champs modifiables et actualise la date de modification. */
    public void update(String name, String identifier, Website website) {
        this.name = name;
        this.identifier = identifier;
        this.website = website;
        this.lastModification = LocalDateTime.now();
    }

    /** Remplace le mot de passe chiffré et écarte tout ancien hash irrécupérable. */
    public void changePasswordCiphertext(String passwordCiphertext) {
        this.passwordCiphertext = passwordCiphertext;
        this.passwordHash = null;
        this.lastModification = LocalDateTime.now();
    }

    /** Initialise les dates au moment de la persistance. */
    @PrePersist
    protected void initializeTimestamps() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (lastModification == null) lastModification = createdAt;
    }

    /** Actualise la date lors de toute modification JPA. */
    @PreUpdate
    protected void markModified() { lastModification = LocalDateTime.now(); }

    /** @return UUID du compte. */
    public UUID getId() { return id; }

    /** @return nom du compte. */
    public String getName() { return name; }

    /** @return identifiant de connexion. */
    public String getIdentifier() { return identifier; }

    /** @return ancien hash BCrypt, non réversible, conservé seulement jusqu’à régularisation. */
    public String getPasswordHash() { return passwordHash; }

    /** @return texte chiffré AES-GCM; ne jamais exposer directement dans une réponse. */
    public String getPasswordCiphertext() { return passwordCiphertext; }

    /** @return vrai si un mot de passe est disponible pour restitution. */
    public boolean isPasswordAvailable() { return passwordCiphertext != null && !passwordCiphertext.isBlank(); }

    /** @return date de création. */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /** @return date de dernière modification. */
    public LocalDateTime getLastModification() { return lastModification; }

    /** @return site obligatoire associé. */
    public Website getWebsite() { return website; }
}
