CREATE DATABASE IF NOT EXISTS agence_immobiliere
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE agence_immobiliere;

-- =============================================
-- TABLE : proprietaire
-- =============================================
CREATE TABLE proprietaire (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    prenom      VARCHAR(100) NOT NULL,
    telephone   VARCHAR(20)  NOT NULL,
    email       VARCHAR(150) UNIQUE,
    num_piece   VARCHAR(50)  NOT NULL COMMENT 'CNI ou passeport',
    adresse     VARCHAR(200)
) ENGINE=InnoDB;

-- =============================================
-- TABLE : bien_immobilier
-- =============================================
CREATE TABLE bien_immobilier (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference           VARCHAR(20) UNIQUE NOT NULL COMMENT 'Ex: IMM-0042',
    type_bien           ENUM('APPARTEMENT','VILLA','STUDIO',
                             'BUREAU','MAGASIN','TERRAIN') NOT NULL,
    superficie_m2       DECIMAL(8,2),
    adresse             VARCHAR(200) NOT NULL,
    quartier            VARCHAR(100),
    loyer_mensuel_fcfa  DECIMAL(10,2) NOT NULL,
    proprietaire_id     BIGINT NOT NULL,
    statut              ENUM('DISPONIBLE','LOUE',
                             'A_VENDRE','EN_TRAVAUX') DEFAULT 'DISPONIBLE',
    description         TEXT,
    photo_filename      VARCHAR(200),
    CONSTRAINT fk_bien_proprietaire
        FOREIGN KEY (proprietaire_id) REFERENCES proprietaire(id)
) ENGINE=InnoDB;

-- =============================================
-- TABLE : locataire
-- =============================================
CREATE TABLE locataire (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom             VARCHAR(100) NOT NULL,
    prenom          VARCHAR(100) NOT NULL,
    telephone       VARCHAR(20)  NOT NULL COMMENT 'Pour SMS de relance',
    email           VARCHAR(150),
    num_piece       VARCHAR(50)  NOT NULL,
    profession      VARCHAR(100),
    caution_versee  DECIMAL(10,2) DEFAULT 0
) ENGINE=InnoDB;

-- =============================================
-- TABLE : contrat_bail
-- =============================================
CREATE TABLE contrat_bail (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    bien_id             BIGINT NOT NULL,
    locataire_id        BIGINT NOT NULL,
    date_debut          DATE   NOT NULL,
    date_fin            DATE   COMMENT 'NULL si durée indéterminée',
    loyer_mensuel_fcfa  DECIMAL(10,2) NOT NULL,
    jour_echeance       INT    DEFAULT 5 COMMENT 'Jour du mois (1-28)',
    statut              ENUM('ACTIF','RESILIE','EXPIRE') DEFAULT 'ACTIF',
    CONSTRAINT fk_contrat_bien
        FOREIGN KEY (bien_id) REFERENCES bien_immobilier(id),
    CONSTRAINT fk_contrat_locataire
        FOREIGN KEY (locataire_id) REFERENCES locataire(id)
) ENGINE=InnoDB;

-- =============================================
-- TABLE : paiement_loyer
-- =============================================
CREATE TABLE paiement_loyer (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    contrat_id        BIGINT        NOT NULL,
    mois_concerne     VARCHAR(7)    NOT NULL COMMENT 'Format AAAA-MM ex: 2024-12',
    montant_paye      DECIMAL(10,2) NOT NULL,
    date_paiement     DATE          NOT NULL DEFAULT (CURRENT_DATE),
    mode              ENUM('ESPECES','VIREMENT','MOBILE_MONEY'),
    numero_quittance  VARCHAR(20)   UNIQUE NOT NULL,
    penalite_retard   DECIMAL(8,2)  DEFAULT 0,
    CONSTRAINT fk_paiement_contrat
        FOREIGN KEY (contrat_id) REFERENCES contrat_bail(id)
) ENGINE=InnoDB;

-- =============================================
-- VUES STATISTIQUES
-- =============================================

-- Taux d'occupation
CREATE VIEW v_taux_occupation AS
SELECT
    COUNT(*) AS total_biens,
    SUM(statut = 'LOUE') AS biens_loues,
    ROUND(SUM(statut = 'LOUE') * 100.0 / COUNT(*), 2) AS taux_occupation_pct
FROM bien_immobilier;

-- Loyers collectés vs attendus par mois
CREATE VIEW v_loyers_mensuel AS
SELECT
    p.mois_concerne,
    COUNT(p.id)          AS nb_paiements,
    SUM(p.montant_paye)  AS total_collecte,
    SUM(c.loyer_mensuel_fcfa) AS total_attendu
FROM paiement_loyer p
JOIN contrat_bail c ON p.contrat_id = c.id
GROUP BY p.mois_concerne
ORDER BY p.mois_concerne DESC;