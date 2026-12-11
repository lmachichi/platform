-- Schéma historique Platform. Sur une base déjà utilisée, Flyway la baseline
-- en version 1 et ignore cette migration antérieure; sur une base vide, elle crée
-- les tables tenants et users avant la migration des ressources globales.
CREATE TABLE IF NOT EXISTS tenants (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    created_at DATETIME NOT NULL,
    status ENUM('ACTIVE', 'SUSPENDED', 'INACTIVE') NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BINARY(16) NOT NULL,
    tenant_id BINARY(16) NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'BLOCKED') NOT NULL,
    role ENUM('OWNER', 'ADMIN', 'USER', 'SUPER_ADMIN') NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email),
    CONSTRAINT fk_users_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id)
) ENGINE=InnoDB;
