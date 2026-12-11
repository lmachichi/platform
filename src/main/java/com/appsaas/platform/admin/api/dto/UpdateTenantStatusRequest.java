package com.appsaas.platform.admin.api.dto;

// Importation de la validation.
import jakarta.validation.constraints.NotNull;

// Importation de l'énumération des statuts.
import com.appsaas.platform.tenants.domain.TenantStatus;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO utilisé pour recevoir le nouveau statut
 * d'une entreprise (Tenant).
 */
public class UpdateTenantStatusRequest {

    // Le nouveau statut ne peut pas être null.
    @NotNull(message = "Le statut est obligatoire.")
    @Schema(description = "Nouveau statut du tenant", example = "SUSPENDED", allowableValues = {"ACTIVE", "SUSPENDED", "INACTIVE"})
    private TenantStatus status;

    // Constructeur vide.
    public UpdateTenantStatusRequest() {
    }

    // Getter : permet de lire le statut.
    public TenantStatus getStatus() {
        return status;
    }

    // Setter : permet à Spring de renseigner le statut reçu.
    public void setStatus(TenantStatus status) {
        this.status = status;
    }
}
