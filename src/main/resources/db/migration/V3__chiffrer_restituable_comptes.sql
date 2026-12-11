-- Ajoute le stockage réversible chiffré. Les anciens password_hash restent
-- intacts : BCrypt ne permet pas de retrouver le secret original.
SET @account_migration_sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'accounts' AND COLUMN_NAME = 'password_ciphertext') = 0,
    'ALTER TABLE accounts ADD COLUMN password_ciphertext TEXT NULL',
    'SELECT 1'
);
PREPARE account_migration_stmt FROM @account_migration_sql;
EXECUTE account_migration_stmt;
DEALLOCATE PREPARE account_migration_stmt;
