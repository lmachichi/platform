package com.appsaas.platform.websites.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Champs modifiables d’un site. */
public class WebsiteRequest {
    @NotBlank(message = "Le nom du site est obligatoire.")
    @Size(max = 150, message = "Le nom du site ne peut pas dépasser 150 caractères.")
    @Schema(description = "Nom obligatoire du site, 150 caractères maximum.", example = "Site Démo")
    private String name;

    /** @return nom reçu. */
    public String getName() { return name; }
    /** @param name nom reçu. */
    public void setName(String name) { this.name = name; }
}
