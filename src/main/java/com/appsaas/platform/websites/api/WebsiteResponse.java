package com.appsaas.platform.websites.api;

import com.appsaas.platform.websites.domain.Website;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/** Champs exposés pour un site. */
public class WebsiteResponse {
    @Schema(example = "44444444-4444-4444-8444-444444444444")
    private final UUID id;
    @Schema(example = "Site Démo")
    private final String name;

    /** Construit la réponse depuis un site persisté. */
    public WebsiteResponse(Website website) { this.id = website.getId(); this.name = website.getName(); }
    /** @return UUID. */
    public UUID getId() { return id; }
    /** @return nom. */
    public String getName() { return name; }
}
