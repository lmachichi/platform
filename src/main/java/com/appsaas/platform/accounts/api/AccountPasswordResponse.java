package com.appsaas.platform.accounts.api;

import io.swagger.v3.oas.annotations.media.Schema;

/** Réponse de l’action explicite de consultation du mot de passe. */
public class AccountPasswordResponse {
    @Schema(description = "Mot de passe en clair; réponse sensible à ne pas journaliser ni conserver.",
            example = "ExempleFictif-2026", accessMode = Schema.AccessMode.READ_ONLY)
    private final String password;

    /** Construit la réponse à partir du secret déchiffré. */
    public AccountPasswordResponse(String password) { this.password = password; }

    /** @return secret déchiffré pour cette consultation explicite. */
    public String getPassword() { return password; }
}
