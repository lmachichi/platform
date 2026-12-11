-- Crée les ressources introduites par l’administration globale. IF NOT EXISTS
-- permet aussi d’appliquer cette migration à la base historique mise à jour
-- auparavant par Hibernate ddl-auto=update.
CREATE TABLE IF NOT EXISTS projects (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS websites (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accounts (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    identifier VARCHAR(180) NULL,
    password_hash VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    last_modification DATETIME NOT NULL,
    website_id BINARY(16) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_accounts_website_id (website_id),
    CONSTRAINT fk_accounts_website FOREIGN KEY (website_id) REFERENCES websites (id)
) ENGINE=InnoDB;

-- Ajoute chaque colonne manquante lorsqu’une table accounts existait déjà.
SET @account_migration_sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'accounts' AND COLUMN_NAME = 'identifier') = 0,
    'ALTER TABLE accounts ADD COLUMN identifier VARCHAR(180) NULL',
    'SELECT 1'
);
PREPARE account_migration_stmt FROM @account_migration_sql;
EXECUTE account_migration_stmt;
DEALLOCATE PREPARE account_migration_stmt;

SET @account_migration_sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'accounts' AND COLUMN_NAME = 'password_hash') = 0,
    'ALTER TABLE accounts ADD COLUMN password_hash VARCHAR(255) NULL',
    'SELECT 1'
);
PREPARE account_migration_stmt FROM @account_migration_sql;
EXECUTE account_migration_stmt;
DEALLOCATE PREPARE account_migration_stmt;

SET @account_migration_sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'accounts' AND COLUMN_NAME = 'created_at') = 0,
    'ALTER TABLE accounts ADD COLUMN created_at DATETIME NULL',
    'SELECT 1'
);
PREPARE account_migration_stmt FROM @account_migration_sql;
EXECUTE account_migration_stmt;
DEALLOCATE PREPARE account_migration_stmt;

SET @account_migration_sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'accounts' AND COLUMN_NAME = 'last_modification') = 0,
    'ALTER TABLE accounts ADD COLUMN last_modification DATETIME NULL',
    'SELECT 1'
);
PREPARE account_migration_stmt FROM @account_migration_sql;
EXECUTE account_migration_stmt;
DEALLOCATE PREPARE account_migration_stmt;

-- Les anciennes lignes reçoivent des dates cohérentes. Aucun identifiant ni
-- mot de passe de connexion n’est inventé pour les comptes déjà existants.
UPDATE accounts
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    last_modification = COALESCE(last_modification, created_at, CURRENT_TIMESTAMP),
    identifier = NULLIF(TRIM(identifier), ''),
    password_hash = NULLIF(password_hash, '');

ALTER TABLE accounts
    MODIFY COLUMN identifier VARCHAR(180) NULL,
    MODIFY COLUMN password_hash VARCHAR(255) NULL,
    MODIFY COLUMN created_at DATETIME NOT NULL,
    MODIFY COLUMN last_modification DATETIME NOT NULL;
