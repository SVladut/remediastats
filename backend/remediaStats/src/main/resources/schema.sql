CREATE TABLE IF NOT EXISTS comanda_speciala (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_user BIGINT NOT NULL,
    nume_pacient VARCHAR(255) NOT NULL DEFAULT '',
    telefon VARCHAR(50) NOT NULL DEFAULT '',
    cim VARCHAR(50) NULL,
    denumire_comerciala VARCHAR(255) NOT NULL DEFAULT '',
    forma_farmaceutica VARCHAR(255) NULL,
    concentratie VARCHAR(255) NULL,
    firma_tara_detinatoare_app VARCHAR(255) NULL,
    ambalaj TEXT NULL,
    cantitate INT NOT NULL DEFAULT 1,
    status_comanda VARCHAR(30) NOT NULL DEFAULT 'NECOMANDAT',
    urgenta VARCHAR(20) NOT NULL DEFAULT 'SCAZUT',
    observatii TEXT NULL,
    data_propunere DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_comanda DATETIME NULL,
    data_receptionare DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

SET @db_name = DATABASE();

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'id_user'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN id_user BIGINT NOT NULL DEFAULT 0'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'nume_pacient'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN nume_pacient VARCHAR(255) NOT NULL DEFAULT '''''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'cim'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN cim VARCHAR(50) NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'denumire_comerciala'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN denumire_comerciala VARCHAR(255) NOT NULL DEFAULT '''''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'forma_farmaceutica'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN forma_farmaceutica VARCHAR(255) NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'concentratie'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN concentratie VARCHAR(255) NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'firma_tara_detinatoare_app'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN firma_tara_detinatoare_app VARCHAR(255) NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'ambalaj'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN ambalaj TEXT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'cantitate'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN cantitate INT NOT NULL DEFAULT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'telefon'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN telefon VARCHAR(50) NOT NULL DEFAULT '''''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'data_comanda'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN data_comanda DATETIME NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'data_receptionare'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN data_receptionare DATETIME NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'observatii'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN observatii TEXT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'created_at'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'updated_at'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'status_comanda'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN status_comanda VARCHAR(30) NOT NULL DEFAULT ''NECOMANDAT'''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'urgenta'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN urgenta VARCHAR(20) NOT NULL DEFAULT ''SCAZUT'''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'comanda_speciala' AND column_name = 'data_propunere'
        ),
        'SELECT 1',
        'ALTER TABLE comanda_speciala ADD COLUMN data_propunere DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE comanda_speciala
SET status_comanda = 'NECOMANDAT'
WHERE status_comanda IS NULL OR status_comanda = '';

UPDATE comanda_speciala
SET urgenta = 'SCAZUT'
WHERE urgenta IS NULL OR urgenta = '';

UPDATE comanda_speciala
SET cantitate = 1
WHERE cantitate IS NULL OR cantitate <= 0;

UPDATE comanda_speciala
SET nume_pacient = COALESCE(NULLIF(nume_pacient, ''), denumire_comerciala, 'Pacient necunoscut')
WHERE nume_pacient IS NULL OR nume_pacient = '';

UPDATE comanda_speciala
SET telefon = COALESCE(NULLIF(telefon, ''), '-')
WHERE telefon IS NULL OR telefon = '';

UPDATE comanda_speciala
SET data_propunere = COALESCE(data_propunere, created_at, CURRENT_TIMESTAMP)
WHERE data_propunere IS NULL;

UPDATE comanda_speciala
SET created_at = COALESCE(created_at, data_propunere, CURRENT_TIMESTAMP)
WHERE created_at IS NULL;

UPDATE comanda_speciala
SET updated_at = COALESCE(updated_at, created_at, data_propunere, CURRENT_TIMESTAMP)
WHERE updated_at IS NULL;

CREATE TABLE IF NOT EXISTS taskuri (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    titlu VARCHAR(255) NOT NULL,
    descriere TEXT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DE_FACUT',
    prioritate VARCHAR(30) NOT NULL DEFAULT 'MEDIE',
    data_scadenta DATE NULL,
    finalizat BOOLEAN NOT NULL DEFAULT FALSE,
    assigned_to BIGINT NULL,
    gestiune_id BIGINT NOT NULL,
    comanda_normala_id BIGINT NULL,
    comanda_speciala_id BIGINT NULL,
    observatii TEXT NULL,
    created_by BIGINT NULL,
    updated_by BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'titlu'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN titlu VARCHAR(255) NOT NULL DEFAULT ''Task fara titlu'''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'descriere'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN descriere TEXT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'status'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT ''DE_FACUT'''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'prioritate'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN prioritate VARCHAR(30) NOT NULL DEFAULT ''MEDIE'''
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'data_scadenta'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN data_scadenta DATE NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'finalizat'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN finalizat BOOLEAN NOT NULL DEFAULT FALSE'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'assigned_to'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN assigned_to BIGINT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'gestiune_id'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN gestiune_id BIGINT NOT NULL DEFAULT 0'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'comanda_normala_id'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN comanda_normala_id BIGINT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'comanda_speciala_id'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN comanda_speciala_id BIGINT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'observatii'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN observatii TEXT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'created_by'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN created_by BIGINT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'updated_by'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN updated_by BIGINT NULL'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'created_at'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND column_name = 'updated_at'
        ),
        'SELECT 1',
        'ALTER TABLE taskuri ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_status'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_status ON taskuri(status)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_prioritate'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_prioritate ON taskuri(prioritate)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_assigned_to'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_assigned_to ON taskuri(assigned_to)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_gestiune_id'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_gestiune_id ON taskuri(gestiune_id)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_data_scadenta'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_data_scadenta ON taskuri(data_scadenta)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
    SELECT IF(
        EXISTS(
            SELECT 1 FROM information_schema.statistics
            WHERE table_schema = @db_name AND table_name = 'taskuri' AND index_name = 'idx_taskuri_finalizat'
        ),
        'SELECT 1',
        'CREATE INDEX idx_taskuri_finalizat ON taskuri(finalizat)'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE taskuri
SET titlu = 'Task fara titlu'
WHERE titlu IS NULL OR TRIM(titlu) = '';

UPDATE taskuri
SET status = 'DE_FACUT'
WHERE status IS NULL OR TRIM(status) = '';

UPDATE taskuri
SET prioritate = 'MEDIE'
WHERE prioritate IS NULL OR TRIM(prioritate) = '';

UPDATE taskuri
SET finalizat = CASE WHEN status = 'FINALIZAT' THEN TRUE ELSE FALSE END
WHERE finalizat IS NULL OR finalizat <> CASE WHEN status = 'FINALIZAT' THEN TRUE ELSE FALSE END;

UPDATE taskuri
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL;

UPDATE taskuri
SET updated_at = COALESCE(updated_at, created_at, CURRENT_TIMESTAMP)
WHERE updated_at IS NULL;
