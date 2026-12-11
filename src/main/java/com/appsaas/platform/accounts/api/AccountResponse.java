package com.appsaas.platform.accounts.api;

import com.appsaas.platform.accounts.domain.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

/** Réponse de compte sans mot de passe, hash ni texte chiffré. */
public class AccountResponse {
    @Schema(example = "55555555-5555-4555-8555-555555555555")
    private final UUID id;
    @Schema(example = "Compte Démo")
    private final String name;
    @Schema(example = "compte.demo")
    private final String identifier;
    @Schema(example = "44444444-4444-4444-8444-444444444444")
    private final UUID websiteId;
    @Schema(example = "Site Démo")
    private final String websiteName;
    @Schema(example = "2026-12-11T10:15:00")
    private final LocalDateTime createdAt;
    @Schema(example = "2026-12-11T11:20:00")
    private final LocalDateTime lastModification;
    @Schema(description = "Indique si le mot de passe est disponible en restitution.", example = "true")
    private final boolean passwordAvailable;

    /** Construit la réponse depuis le compte et son site. */
    public AccountResponse(Account account) {
        this.id = account.getId();
        this.name = account.getName();
        this.websiteId = account.getWebsite().getId();
        this.websiteName = account.getWebsite().getName();
        this.identifier = account.getIdentifier();
        this.createdAt = account.getCreatedAt();
        this.lastModification = account.getLastModification();
        this.passwordAvailable = account.isPasswordAvailable();
    }
    /** @return UUID du compte. */
    public UUID getId() { return id; }
    /** @return nom du compte. */
    public String getName() { return name; }
    /** @return UUID du site associé. */
    public UUID getWebsiteId() { return websiteId; }
    /** @return nom du site associé. */
    public String getWebsiteName() { return websiteName; }
    /** @return identifiant de connexion; aucun mot de passe n’est exposé. */
    public String getIdentifier() { return identifier; }
    /** @return date de création. */
    public LocalDateTime getCreatedAt() { return createdAt; }
    /** @return date de dernière modification. */
    public LocalDateTime getLastModification() { return lastModification; }
    /** @return vrai si le mot de passe peut être restitué. */
    public boolean isPasswordAvailable() { return passwordAvailable; }
}
