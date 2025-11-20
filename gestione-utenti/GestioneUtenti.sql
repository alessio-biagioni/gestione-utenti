--  DATABASE: gestione_utenti
--  Script SQL per il progetto "Gestione Utenti"
--  Autore: Alessio Biagioni

DROP DATABASE IF EXISTS gestione_utenti;

CREATE DATABASE gestioneutenti
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE gestioneutenti;

-- Creazione Tabella UTENTI

CREATE TABLE utenti (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,

    nome VARCHAR(50) NOT NULL,
    cognome VARCHAR(50) NOT NULL,

    codice_fiscale VARCHAR(16) 
        COLLATE utf8mb4_unicode_ci 
        NOT NULL,

    data_nascita DATE NOT NULL,

    creation_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_modify_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP 
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_codice_fiscale (codice_fiscale)
);

-- Inserimenti di esempio (opzionali)

INSERT INTO utenti (nome, cognome, codice_fiscale, data_nascita)
VALUES
('Mario', 'Rossi', 'RSSMRA80A01H501U', '1980-01-01'),
('Luigi', 'Bianchi', 'BNCLGU90B12F205G', '1990-02-12');
