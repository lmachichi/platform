package com.appsaas.platform.environments.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Les valeurs secrètes ne sont acceptées que dans les requêtes d’écriture. */
public class EnvironmentRequest {
    @NotBlank(message = "Le nom de l’environnement est obligatoire.")
    @Size(max = 150, message = "Le nom ne peut pas dépasser 150 caractères.")
    private String name;

    @Size(max = 4000, message = "La description ne peut pas dépasser 4 000 caractères.")
    private String description;

    @Size(max = 4000) private String dbHostAiven;
    @Size(max = 20) private String dbPortAiven;
    @Size(max = 255) private String dbNameAivenPlatform;
    @Size(max = 255) private String dbUserAiven;
    @Size(max = 4000) private String dbPasswordAiven;
    @Size(max = 4000) private String jwtSecret;
    @Size(max = 320) private String superAdminEmail;
    @Size(max = 180) private String superAdminName;
    @Size(max = 4000) private String superAdminPassword;
    @Size(max = 4000) private String accountPasswordEncryptionKey;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDbHostAiven() { return dbHostAiven; }
    public void setDbHostAiven(String value) { this.dbHostAiven = value; }
    public String getDbPortAiven() { return dbPortAiven; }
    public void setDbPortAiven(String value) { this.dbPortAiven = value; }
    public String getDbNameAivenPlatform() { return dbNameAivenPlatform; }
    public void setDbNameAivenPlatform(String value) { this.dbNameAivenPlatform = value; }
    public String getDbUserAiven() { return dbUserAiven; }
    public void setDbUserAiven(String value) { this.dbUserAiven = value; }
    public String getDbPasswordAiven() { return dbPasswordAiven; }
    public void setDbPasswordAiven(String value) { this.dbPasswordAiven = value; }
    public String getJwtSecret() { return jwtSecret; }
    public void setJwtSecret(String value) { this.jwtSecret = value; }
    public String getSuperAdminEmail() { return superAdminEmail; }
    public void setSuperAdminEmail(String value) { this.superAdminEmail = value; }
    public String getSuperAdminName() { return superAdminName; }
    public void setSuperAdminName(String value) { this.superAdminName = value; }
    public String getSuperAdminPassword() { return superAdminPassword; }
    public void setSuperAdminPassword(String value) { this.superAdminPassword = value; }
    public String getAccountPasswordEncryptionKey() { return accountPasswordEncryptionKey; }
    public void setAccountPasswordEncryptionKey(String value) { this.accountPasswordEncryptionKey = value; }
}
