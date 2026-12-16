-- MediCore: MIGRATION for an EXISTING `patients` table.
-- Run this AFTER 02_create_tables.sql. It only ADDS missing columns. It never drops or deletes anything.
-- Before running, take a backup:   mysqldump -u root -p medicore > medicore_backup.sql
-- To inspect your current table first:   DESCRIBE patients;
USE medicore;

DROP PROCEDURE IF EXISTS add_col_if_missing;
DELIMITER //
CREATE PROCEDURE add_col_if_missing(IN col VARCHAR(64), IN definition VARCHAR(255))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = 'medicore' AND TABLE_NAME = 'patients' AND COLUMN_NAME = col) THEN
        SET @sql = CONCAT('ALTER TABLE patients ADD COLUMN ', col, ' ', definition);
        PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

-- The Java code needs these columns (existing ones are left alone):
CALL add_col_if_missing('name',       "VARCHAR(100) NOT NULL DEFAULT 'Unknown'");
CALL add_col_if_missing('age',        'INT NOT NULL DEFAULT 0');
CALL add_col_if_missing('gender',     "VARCHAR(10) NOT NULL DEFAULT 'Other'");
CALL add_col_if_missing('phone',      "VARCHAR(15) NOT NULL DEFAULT '0000000000'");
CALL add_col_if_missing('address',    'VARCHAR(255) NULL');
CALL add_col_if_missing('created_at', 'TIMESTAMP DEFAULT CURRENT_TIMESTAMP');

DROP PROCEDURE add_col_if_missing;

-- NOTE: The primary key must be called patient_id. If your old table uses a different key name
-- (for example `id`), rename it WITHOUT losing data:
--   ALTER TABLE patients CHANGE id patient_id INT AUTO_INCREMENT;
-- Likewise if your old column is called `patient_name`:
--   ALTER TABLE patients CHANGE patient_name name VARCHAR(100) NOT NULL;
