CREATE TABLE IF NOT EXISTS environments (
    id BINARY(16) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    password_ciphertext LONGTEXT NOT NULL,
    created_at DATETIME NOT NULL,
    last_modified_at DATETIME NOT NULL,
    deleted_at DATETIME NULL,
    PRIMARY KEY (id),
    KEY idx_environments_deleted_modified (deleted_at, last_modified_at),
    KEY idx_environments_name (name)
) ENGINE=InnoDB;
