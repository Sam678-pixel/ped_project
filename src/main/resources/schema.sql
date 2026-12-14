-- ============================================================
-- SCHÉMA FONEA/PED — Version alignée sur le MLD
-- Compatible PostgreSQL / H2
-- ============================================================

-- ==================== RÉFÉRENTIELS ====================
CREATE TABLE IF NOT EXISTS Secteur (
    idSecteur VARCHAR(50) PRIMARY KEY,
    libelle   VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS Domaine (
    idDomain VARCHAR(50) PRIMARY KEY,
    libelle  VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS TypeContrat (
    idTypeContrat VARCHAR(50) PRIMARY KEY,
    libelle       VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS MotifDecrochage (
    idMotifDecrochage VARCHAR(50) PRIMARY KEY,
    libelle           VARCHAR(50) NOT NULL,
    typeMotif         VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS MotifResiliation (
    idMotifResiliation VARCHAR(50) PRIMARY KEY,
    libelle            VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS TypeDocument (
    idTypedocument VARCHAR(50) PRIMARY KEY,
    libelle        VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS TechniqueLinguistique (
    idTechLing VARCHAR(50) PRIMARY KEY,
    libelle    VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS PrerequisFormation (
    idPrerequis VARCHAR(50) PRIMARY KEY,
    libelle     VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS Competence (
    idCompetence VARCHAR(50) PRIMARY KEY,
    libelle      VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS Metier (
    idMetier  VARCHAR(50) PRIMARY KEY,
    libelle   VARCHAR(50) NOT NULL,
    idSecteur VARCHAR(50),
    FOREIGN KEY (idSecteur) REFERENCES Secteur(idSecteur)
);

CREATE TABLE IF NOT EXISTS Qualification (
    idQualification VARCHAR(50) PRIMARY KEY,
    libelle         VARCHAR(50) NOT NULL,
    idMetier        VARCHAR(50),
    FOREIGN KEY (idMetier) REFERENCES Metier(idMetier)
);

CREATE TABLE IF NOT EXISTS Poste (
    idPoste  VARCHAR(50) PRIMARY KEY,
    libelle  VARCHAR(50) NOT NULL,
    idMetier VARCHAR(50),
    FOREIGN KEY (idMetier) REFERENCES Metier(idMetier)
);

CREATE TABLE IF NOT EXISTS Critere (
    idCritere      VARCHAR(50) PRIMARY KEY,
    ageMin         INT,
    ageMax         INT,
    NiveauDiplome  VARCHAR(50)
);

-- ==================== SÉCURITÉ ====================
CREATE TABLE IF NOT EXISTS Role (
    idRole      VARCHAR(50) PRIMARY KEY,
    codeRole    VARCHAR(50),
    libelleRole VARCHAR(50),
    actif       BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS Permission (
    idPermission   VARCHAR(50) PRIMARY KEY,
    codePermission VARCHAR(50),
    description    TEXT,
    actif          BOOLEAN NOT NULL DEFAULT TRUE
);

-- Utilisateur = (idUtilisateur, email, password, derniereConnexion, telephone, #idRole)
-- La colonne password fait 100 caracteres et non 50 : le hash BCrypt en
-- occupe 60 ($2a$10$ + 53). La reduire a 50 rendrait toute connexion impossible.
-- L'email est l'identifiant de connexion : il doit etre unique.
CREATE TABLE IF NOT EXISTS Utilisateur (
    idUtilisateur      VARCHAR(50) PRIMARY KEY,
    email              VARCHAR(50),
    password           VARCHAR(100),
    derniereConnexion  DATETIME,
    telephone          VARCHAR(50),
    idRole             VARCHAR(50),
    actif              BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_utilisateur_email UNIQUE (email),
    FOREIGN KEY (idRole) REFERENCES Role(idRole)
);

CREATE TABLE IF NOT EXISTS AgentFonea (
    idAgent       VARCHAR(50) PRIMARY KEY,
    nom           VARCHAR(50),
    prenom        VARCHAR(50),
    fonction      VARCHAR(50),
    idUtilisateur VARCHAR(50),
    email         VARCHAR(100),
    sexe          VARCHAR(10),
    telephone     VARCHAR(50),
    adresse       VARCHAR(255),
    FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(idUtilisateur)
);

-- Compte de connexion rattaché à un agent FONEA.
-- Le login est unique ; le mot de passe stocke un hash BCrypt (60 caracteres,
-- d'ou VARCHAR(255) pour absorber un futur changement d'algorithme).
CREATE TABLE IF NOT EXISTS Compte (
    idCompte VARCHAR(50) PRIMARY KEY,
    idAgent  VARCHAR(50),
    login    VARCHAR(100),
    password VARCHAR(255),
    profil   VARCHAR(50),
    CONSTRAINT uq_compte_login UNIQUE (login),
    FOREIGN KEY (idAgent) REFERENCES AgentFonea(idAgent)
);

-- Sessions JWT, tentatives de connexion et verrouillage temporaire des utilisateurs.
CREATE TABLE IF NOT EXISTS SessionUtilisateur (
    idSession       VARCHAR(36) PRIMARY KEY,
    idUtilisateur   VARCHAR(50) NOT NULL,
    dateOuverture   DATETIME NOT NULL,
    dateExpiration  DATETIME NOT NULL,
    adresseIp       VARCHAR(64),
    userAgent       VARCHAR(512),
    revoquee        BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_session_utilisateur_active (idUtilisateur, revoquee, dateExpiration),
    CONSTRAINT fk_session_utilisateur FOREIGN KEY (idUtilisateur)
        REFERENCES Utilisateur(idUtilisateur) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS TentativeConnexion (
    idTentative     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    idUtilisateur   VARCHAR(50),
    identifiant     VARCHAR(255) NOT NULL,
    dateTentative   DATETIME NOT NULL,
    reussie         BOOLEAN NOT NULL,
    adresseIp       VARCHAR(64),
    motif           VARCHAR(255),
    suspecte        BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_tentative_identifiant_date (identifiant, dateTentative),
    INDEX idx_tentative_suspecte_date (suspecte, dateTentative),
    CONSTRAINT fk_tentative_utilisateur FOREIGN KEY (idUtilisateur)
        REFERENCES Utilisateur(idUtilisateur) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS VerrouillageUtilisateur (
    idUtilisateur   VARCHAR(50) PRIMARY KEY,
    verrouilleJusqua DATETIME NOT NULL,
    motif            VARCHAR(255),
    CONSTRAINT fk_verrouillage_utilisateur FOREIGN KEY (idUtilisateur)
        REFERENCES Utilisateur(idUtilisateur) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS HistoriqueAdministration (
    idEvenement     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    typeEvenement   VARCHAR(80) NOT NULL,
    entite          VARCHAR(40) NOT NULL,
    idEntite        VARCHAR(100),
    idAdministrateur VARCHAR(50),
    description     TEXT,
    dateEvenement   DATETIME NOT NULL,
    INDEX idx_historique_entite (entite, idEntite, dateEvenement),
    INDEX idx_historique_admin (idAdministrateur, dateEvenement)
);

CREATE TABLE IF NOT EXISTS Notification (
    idNotification   VARCHAR(50) PRIMARY KEY,
    typeNotification VARCHAR(50),
    message          TEXT,
    dateEnvoi        TIMESTAMP,
    lue              BOOLEAN,
    idUtilisateur    VARCHAR(50),
    FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(idUtilisateur)
);

-- ==================== ENTREPRISE ====================
CREATE TABLE IF NOT EXISTS Entreprise (
    idEntreprise  VARCHAR(50) PRIMARY KEY,
    raisonSociale VARCHAR(50),
    adresse       VARCHAR(50),
    niu           VARCHAR(50),
    idUtilisateur VARCHAR(50),
    FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(idUtilisateur)
);

-- ==================== DIPLÔMÉ ====================
CREATE TABLE IF NOT EXISTS `Diplomé` (
    `idDiplomé`     VARCHAR(50) PRIMARY KEY,
    nom             VARCHAR(50),
    prenom          VARCHAR(20),
    dateNaissance   DATE,
    sexe            VARCHAR(10),
    niveauDiplome   VARCHAR(50),
    `annéeOptention` VARCHAR(50),
    Filiere         VARCHAR(50),
    idUtilisateur   VARCHAR(50),
    FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(idUtilisateur)
);

-- ==================== CONVENTION ====================
CREATE TABLE IF NOT EXISTS Convention (
    idConvention    VARCHAR(50) PRIMARY KEY,
    dateEffet       DATE,
    tauxFonea       DECIMAL(15,2),
    tauxEntreprise       DECIMAL(15,2),
    StatutConvention VARCHAR(50),
    TypeConvention  VARCHAR(50),
    idEntreprise    VARCHAR(50),
    cheminPdf       VARCHAR(255),
    hashPdf         VARCHAR(128),
    FOREIGN KEY (idEntreprise) REFERENCES Entreprise(idEntreprise)
);

CREATE TABLE IF NOT EXISTS Resiliation (
    idResiliation   VARCHAR(50) PRIMARY KEY,
    dateResiliation DATE,
    initiateur      VARCHAR(50),
    idConvention    VARCHAR(50),
    `precision`     TEXT,
    FOREIGN KEY (idConvention) REFERENCES Convention(idConvention)
);

-- ==================== OFFRES ====================
CREATE TABLE IF NOT EXISTS OffresStage (
    idOffre       VARCHAR(50) PRIMARY KEY,
    intitule      VARCHAR(100),
    description   TEXT,
    villeStage    VARCHAR(50),
    dureeMois     INT,
    StatutOffre   VARCHAR(50),
    nbrePlaces    INT,
    idPoste       VARCHAR(50),
    idDomain      VARCHAR(50),
    idConvention  VARCHAR(50),
    dateCloture   DATE,
    version       INT NOT NULL DEFAULT 0,
    idCreateur    VARCHAR(50),
    idDernierModificateur VARCHAR(50),
    idValidateur  VARCHAR(50),
    dateCreation  DATETIME,
    dateSoumission DATETIME,
    dateValidation DATETIME,
    dateDerniereModification DATETIME,
    dejaPubliee   BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (idPoste) REFERENCES Poste(idPoste),
    FOREIGN KEY (idDomain) REFERENCES Domaine(idDomain),
    FOREIGN KEY (idConvention) REFERENCES Convention(idConvention)
);

CREATE TABLE IF NOT EXISTS Publication (
    idPublication  VARCHAR(50) PRIMARY KEY,
    datePublication DATE,
    dateExpiration  DATE,
    idAgent         VARCHAR(50),
    idOffre         VARCHAR(50),
    FOREIGN KEY (idAgent) REFERENCES AgentFonea(idAgent),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre)
);

-- ==================== RECRUTEMENT ====================
CREATE TABLE IF NOT EXISTS Candidature (
    idCandidature      VARCHAR(50) PRIMARY KEY,
    dateDepot          DATE,
    StatutCandidature  VARCHAR(50),
    `idDiplomé`        VARCHAR(50),
    idPublication      VARCHAR(50),
    idAuteurAnnulation VARCHAR(50),
    dateAnnulation     DATETIME,
    motifAnnulation    VARCHAR(255),
    phaseAnnulation    VARCHAR(50),
    idAuteurRejet      VARCHAR(50),
    dateRejet          DATETIME,
    motifRejet         VARCHAR(255),
    FOREIGN KEY (`idDiplomé`) REFERENCES `Diplomé`(`idDiplomé`),
    FOREIGN KEY (idPublication) REFERENCES Publication(idPublication)
);

CREATE TABLE IF NOT EXISTS Document (
    idDocument     VARCHAR(50) PRIMARY KEY,
    cheminFichier  VARCHAR(255),
    `idDiplomé`    VARCHAR(50),
    idTypedocument VARCHAR(50),
    FOREIGN KEY (`idDiplomé`) REFERENCES `Diplomé`(`idDiplomé`),
    FOREIGN KEY (idTypedocument) REFERENCES TypeDocument(idTypedocument)
);

CREATE TABLE IF NOT EXISTS Preselection (
    idPreselection     VARCHAR(50) PRIMARY KEY,
    datePreselection   DATE,
    StatutPreselection VARCHAR(50),
    idAgent            VARCHAR(50),
    idCandidature      VARCHAR(50),
    idLot              VARCHAR(50),
    dateValidation     DATE,
    dateFinValidite    DATE,
    FOREIGN KEY (idAgent) REFERENCES AgentFonea(idAgent),
    FOREIGN KEY (idCandidature) REFERENCES Candidature(idCandidature)
);

CREATE TABLE IF NOT EXISTS Selection (
    idSelection         VARCHAR(50) PRIMARY KEY,
    dateSelection       DATE,
    StatutSelection     VARCHAR(50),
    idPreselection      VARCHAR(50),
    idAuteurAnnulation  VARCHAR(50),
    dateAnnulation      DATETIME,
    motifAnnulation     VARCHAR(255),
    FOREIGN KEY (idPreselection) REFERENCES Preselection(idPreselection)
);

-- ==================== MISE EN STAGE ====================
CREATE TABLE IF NOT EXISTS MiseEnStage (
    idMiseStage   VARCHAR(50) PRIMARY KEY,
    dateDebut     DATE,
    dateFin       DATE,
    StatutStage   VARCHAR(50),
    idSelection   VARCHAR(50),
    idEntreprise  VARCHAR(50),
    idAuteurAnnulation VARCHAR(50),
    dateAnnulation     DATETIME,
    motifAnnulation    VARCHAR(255),
    sansInsertion      BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (idSelection) REFERENCES Selection(idSelection),
    FOREIGN KEY (idEntreprise) REFERENCES Entreprise(idEntreprise)
);

CREATE TABLE IF NOT EXISTS Decrochage (
    idDecrochage   VARCHAR(50) PRIMARY KEY,
    DateDecrochage DATE,
    idMiseStage    VARCHAR(50),
    idAuteur       VARCHAR(50),
    idMotifDecrochage VARCHAR(50),
    motif          VARCHAR(255),
    FOREIGN KEY (idMiseStage) REFERENCES MiseEnStage(idMiseStage),
    FOREIGN KEY (idMotifDecrochage) REFERENCES MotifDecrochage(idMotifDecrochage)
);

CREATE TABLE IF NOT EXISTS Renouvellement (
    idRenouvellement VARCHAR(50) PRIMARY KEY,
    dateDebut        DATE,
    dateFin          DATE,
    idMiseStage      VARCHAR(50),
    FOREIGN KEY (idMiseStage) REFERENCES MiseEnStage(idMiseStage)
);

-- ==================== INSERTION ====================
CREATE TABLE IF NOT EXISTS Insertion (
    idInsertion   VARCHAR(50) PRIMARY KEY,
    DateEmbauche  DATE,
    idPoste       VARCHAR(50),
    idMiseStage   VARCHAR(50),
    FOREIGN KEY (idPoste) REFERENCES Poste(idPoste),
    FOREIGN KEY (idMiseStage) REFERENCES MiseEnStage(idMiseStage)
);

CREATE TABLE IF NOT EXISTS Contrat (
    idContrat     VARCHAR(50) PRIMARY KEY,
    dateDebut     DATE,
    dateFin       DATE,
    Salaire       DECIMAL(12,2),
    idTypeContrat VARCHAR(50),
    idInsertion   VARCHAR(50),
    statutContrat VARCHAR(50),
    dateReponse   DATE,
    motifRefus    VARCHAR(255),
    FOREIGN KEY (idTypeContrat) REFERENCES TypeContrat(idTypeContrat),
    FOREIGN KEY (idInsertion) REFERENCES Insertion(idInsertion)
);

-- ==================== LIAISONS ====================
CREATE TABLE IF NOT EXISTS piece_a_joindre (
    idCandidature VARCHAR(50),
    idDocument    VARCHAR(50),
    PRIMARY KEY (idCandidature, idDocument),
    FOREIGN KEY (idCandidature) REFERENCES Candidature(idCandidature),
    FOREIGN KEY (idDocument) REFERENCES Document(idDocument)
);

CREATE TABLE IF NOT EXISTS accorder (
    idRole       VARCHAR(50),
    idPermission VARCHAR(50),
    PRIMARY KEY (idRole, idPermission),
    FOREIGN KEY (idRole) REFERENCES Role(idRole),
    FOREIGN KEY (idPermission) REFERENCES Permission(idPermission)
);

CREATE TABLE IF NOT EXISTS appartient_a (
    idEntreprise VARCHAR(50),
    idSecteur    VARCHAR(50),
    PRIMARY KEY (idEntreprise, idSecteur),
    FOREIGN KEY (idEntreprise) REFERENCES Entreprise(idEntreprise),
    FOREIGN KEY (idSecteur) REFERENCES Secteur(idSecteur)
);

CREATE TABLE IF NOT EXISTS est_soumise_a (
    idOffre   VARCHAR(50),
    idCritere VARCHAR(50),
    PRIMARY KEY (idOffre, idCritere),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre),
    FOREIGN KEY (idCritere) REFERENCES Critere(idCritere)
);

CREATE TABLE IF NOT EXISTS offre_competence (
    idOffre      VARCHAR(50),
    idCompetence VARCHAR(50),
    PRIMARY KEY (idOffre, idCompetence),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre),
    FOREIGN KEY (idCompetence) REFERENCES Competence(idCompetence)
);

CREATE TABLE IF NOT EXISTS offre_prerequis (
    idOffre     VARCHAR(50),
    idPrerequis  VARCHAR(50),
    PRIMARY KEY (idOffre, idPrerequis),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre),
    FOREIGN KEY (idPrerequis) REFERENCES PrerequisFormation(idPrerequis)
);

CREATE TABLE IF NOT EXISTS requiert_technique (
    idCritere  VARCHAR(50),
    idTechLing VARCHAR(50),
    PRIMARY KEY (idCritere, idTechLing),
    FOREIGN KEY (idCritere) REFERENCES Critere(idCritere),
    FOREIGN KEY (idTechLing) REFERENCES TechniqueLinguistique(idTechLing)
);

CREATE TABLE IF NOT EXISTS requiert_prerequis (
    idCritere   VARCHAR(50),
    idPrerequis VARCHAR(50),
    PRIMARY KEY (idCritere, idPrerequis),
    FOREIGN KEY (idCritere) REFERENCES Critere(idCritere),
    FOREIGN KEY (idPrerequis) REFERENCES PrerequisFormation(idPrerequis)
);

CREATE TABLE IF NOT EXISTS evaluer (
    idPreselection VARCHAR(50),
    idCritere      VARCHAR(50),
    estSatisfait   VARCHAR(50),
    PRIMARY KEY (idPreselection, idCritere),
    FOREIGN KEY (idPreselection) REFERENCES Preselection(idPreselection),
    FOREIGN KEY (idCritere) REFERENCES Critere(idCritere)
);

CREATE TABLE IF NOT EXISTS vise (
    idOffre         VARCHAR(50),
    idQualification VARCHAR(50),
    PRIMARY KEY (idOffre, idQualification),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre),
    FOREIGN KEY (idQualification) REFERENCES Qualification(idQualification)
);

CREATE TABLE IF NOT EXISTS developpe (
    idQualification VARCHAR(50),
    idCompetence    VARCHAR(50),
    PRIMARY KEY (idQualification, idCompetence),
    FOREIGN KEY (idQualification) REFERENCES Qualification(idQualification),
    FOREIGN KEY (idCompetence) REFERENCES Competence(idCompetence)
);

CREATE TABLE IF NOT EXISTS exige (
    idCritere    VARCHAR(50),
    idCompetence VARCHAR(50),
    PRIMARY KEY (idCritere, idCompetence),
    FOREIGN KEY (idCritere) REFERENCES Critere(idCritere),
    FOREIGN KEY (idCompetence) REFERENCES Competence(idCompetence)
);

CREATE TABLE IF NOT EXISTS necessite (
    idCompetence VARCHAR(50),
    idPoste      VARCHAR(50),
    PRIMARY KEY (idCompetence, idPoste),
    FOREIGN KEY (idCompetence) REFERENCES Competence(idCompetence),
    FOREIGN KEY (idPoste) REFERENCES Poste(idPoste)
);

CREATE TABLE IF NOT EXISTS est_justifiee_par (
    idResiliation      VARCHAR(50),
    idMotifResiliation VARCHAR(50),
    PRIMARY KEY (idResiliation, idMotifResiliation),
    FOREIGN KEY (idResiliation) REFERENCES Resiliation(idResiliation),
    FOREIGN KEY (idMotifResiliation) REFERENCES MotifResiliation(idMotifResiliation)
);

CREATE TABLE IF NOT EXISTS est_justifie_par (
    idDecrochage      VARCHAR(50),
    idMotifDecrochage VARCHAR(50),
    PRIMARY KEY (idDecrochage, idMotifDecrochage),
    FOREIGN KEY (idDecrochage) REFERENCES Decrochage(idDecrochage),
    FOREIGN KEY (idMotifDecrochage) REFERENCES MotifDecrochage(idMotifDecrochage)
);

CREATE TABLE IF NOT EXISTS possede (
    `idDiplomé`  VARCHAR(50),
    idCompetence VARCHAR(50),
    PRIMARY KEY (`idDiplomé`, idCompetence),
    FOREIGN KEY (`idDiplomé`) REFERENCES `Diplomé`(`idDiplomé`),
    FOREIGN KEY (idCompetence) REFERENCES Competence(idCompetence)
);
-- Référentiel utilisé par CreerConventionUseCase (table absente du MLD initial).
CREATE TABLE IF NOT EXISTS Programme (
    idProgramme   VARCHAR(50) PRIMARY KEY,
    libelle       VARCHAR(100),
    typeProgramme VARCHAR(50)
);

-- ==================== MIGRATIONS ====================
-- Le hash BCrypt fait 60 caractères : la colonne doit être élargie.
-- MODIFY est idempotent, l'instruction peut être rejouée à chaque démarrage.
ALTER TABLE Utilisateur MODIFY COLUMN password VARCHAR(100);

-- derniereConnexion : TIMESTAMP -> DATETIME (plage 1000-9999, pas de limite
-- 2038 et pas de conversion automatique de fuseau). MODIFY est idempotent.
ALTER TABLE Utilisateur MODIFY COLUMN derniereConnexion DATETIME NULL;

-- Email unique : c'est l'identifiant de connexion (verifie avant ajout,
-- aucun doublon ni valeur vide en base). La contrainte n'est posee qu'une fois.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Utilisateur'
          AND INDEX_NAME = 'uq_utilisateur_email'),
    'ALTER TABLE Utilisateur ADD CONSTRAINT uq_utilisateur_email UNIQUE (email)',
    'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- ==================== MIGRATIONS COMPTES / ROLES ====================
-- Etat d'activation des utilisateurs et des roles (Modules A et B).
-- Ajout idempotent pour les bases creees avant ces colonnes.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Utilisateur' AND COLUMN_NAME = 'actif'), 'ALTER TABLE Utilisateur ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Role' AND COLUMN_NAME = 'actif'), 'ALTER TABLE Role ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
-- Module C : état d'activation des permissions.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Permission' AND COLUMN_NAME = 'actif'), 'ALTER TABLE Permission ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- ==================== MIGRATIONS AGENTFONEA ====================
-- Coordonnées complètes de l'agent : email, sexe, téléphone et adresse.
-- Ajout idempotent pour les bases créées avant cet enrichissement.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'AgentFonea' AND COLUMN_NAME = 'email'), 'ALTER TABLE AgentFonea ADD COLUMN email VARCHAR(100)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'AgentFonea' AND COLUMN_NAME = 'sexe'), 'ALTER TABLE AgentFonea ADD COLUMN sexe VARCHAR(10)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'AgentFonea' AND COLUMN_NAME = 'telephone'), 'ALTER TABLE AgentFonea ADD COLUMN telephone VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'AgentFonea' AND COLUMN_NAME = 'adresse'), 'ALTER TABLE AgentFonea ADD COLUMN adresse VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- ==================== MIGRATIONS FK ====================
-- FK Decrochage.idMotifDecrochage absente des bases creees avant l'ajout du
-- motif de decrochage (presente dans le CREATE TABLE ci-dessus). La table
-- decrochage etant vide, l'ajout ne peut rencontrer d'orphelin.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Decrochage'
          AND COLUMN_NAME = 'idMotifDecrochage'
          AND REFERENCED_TABLE_NAME = 'MotifDecrochage'),
    'ALTER TABLE Decrochage ADD FOREIGN KEY (idMotifDecrochage) REFERENCES MotifDecrochage(idMotifDecrochage)',
    'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- ==================== MIGRATIONS PED1 ====================
-- Colonne historique mal nommée : SatutConvention -> StatutConvention.
SET @sql = IF(
    EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
           AND TABLE_NAME = 'Convention' AND COLUMN_NAME = 'SatutConvention')
    AND NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
           AND TABLE_NAME = 'Convention' AND COLUMN_NAME = 'StatutConvention'),
    'ALTER TABLE Convention CHANGE COLUMN SatutConvention StatutConvention VARCHAR(50)',
    'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Convention : PDF signé et empreinte (RG-02).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Convention' AND COLUMN_NAME = 'cheminPdf'), 'ALTER TABLE Convention ADD COLUMN cheminPdf VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Convention' AND COLUMN_NAME = 'hashPdf'), 'ALTER TABLE Convention ADD COLUMN hashPdf VARCHAR(128)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Resiliation : precision libre en complement du motif du referentiel (RG-04).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Resiliation' AND COLUMN_NAME = 'precision'), 'ALTER TABLE Resiliation ADD COLUMN `precision` TEXT', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Offre : concurrence, date de clôture et audit minimal (RG-18 à RG-20).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'version'), 'ALTER TABLE OffresStage ADD COLUMN version INT NOT NULL DEFAULT 0', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dateCloture'), 'ALTER TABLE OffresStage ADD COLUMN dateCloture DATE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'idCreateur'), 'ALTER TABLE OffresStage ADD COLUMN idCreateur VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'idDernierModificateur'), 'ALTER TABLE OffresStage ADD COLUMN idDernierModificateur VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'idValidateur'), 'ALTER TABLE OffresStage ADD COLUMN idValidateur VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dateCreation'), 'ALTER TABLE OffresStage ADD COLUMN dateCreation DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dateSoumission'), 'ALTER TABLE OffresStage ADD COLUMN dateSoumission DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dateValidation'), 'ALTER TABLE OffresStage ADD COLUMN dateValidation DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dateDerniereModification'), 'ALTER TABLE OffresStage ADD COLUMN dateDerniereModification DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
-- Marqueur de première publication (RG-22) : la première publication notifie
-- tous les diplômés (voir ValiderOffreUseCase), les republications non.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'OffresStage' AND COLUMN_NAME = 'dejaPubliee'), 'ALTER TABLE OffresStage ADD COLUMN dejaPubliee BOOLEAN NOT NULL DEFAULT FALSE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Candidature : traçabilité des annulations (RG-29).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'idAuteurAnnulation'), 'ALTER TABLE Candidature ADD COLUMN idAuteurAnnulation VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'dateAnnulation'), 'ALTER TABLE Candidature ADD COLUMN dateAnnulation DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'motifAnnulation'), 'ALTER TABLE Candidature ADD COLUMN motifAnnulation VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'phaseAnnulation'), 'ALTER TABLE Candidature ADD COLUMN phaseAnnulation VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Candidature : traçabilité des rejets (RG-23, §1.2).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'idAuteurRejet'), 'ALTER TABLE Candidature ADD COLUMN idAuteurRejet VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'dateRejet'), 'ALTER TABLE Candidature ADD COLUMN dateRejet DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Candidature' AND COLUMN_NAME = 'motifRejet'), 'ALTER TABLE Candidature ADD COLUMN motifRejet VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Présélection : lots et validité de 3 mois (RG-31 à RG-38).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Preselection' AND COLUMN_NAME = 'idLot'), 'ALTER TABLE Preselection ADD COLUMN idLot VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Preselection' AND COLUMN_NAME = 'dateValidation'), 'ALTER TABLE Preselection ADD COLUMN dateValidation DATE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Preselection' AND COLUMN_NAME = 'dateFinValidite'), 'ALTER TABLE Preselection ADD COLUMN dateFinValidite DATE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Sélection : traçabilité des annulations.
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Selection' AND COLUMN_NAME = 'idAuteurAnnulation'), 'ALTER TABLE Selection ADD COLUMN idAuteurAnnulation VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Selection' AND COLUMN_NAME = 'dateAnnulation'), 'ALTER TABLE Selection ADD COLUMN dateAnnulation DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Selection' AND COLUMN_NAME = 'motifAnnulation'), 'ALTER TABLE Selection ADD COLUMN motifAnnulation VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Mise en stage : annulation et stage terminé sans insertion (RG-28, RG-52).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'MiseEnStage' AND COLUMN_NAME = 'idAuteurAnnulation'), 'ALTER TABLE MiseEnStage ADD COLUMN idAuteurAnnulation VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'MiseEnStage' AND COLUMN_NAME = 'dateAnnulation'), 'ALTER TABLE MiseEnStage ADD COLUMN dateAnnulation DATETIME', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'MiseEnStage' AND COLUMN_NAME = 'motifAnnulation'), 'ALTER TABLE MiseEnStage ADD COLUMN motifAnnulation VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'MiseEnStage' AND COLUMN_NAME = 'sansInsertion'), 'ALTER TABLE MiseEnStage ADD COLUMN sansInsertion BOOLEAN NOT NULL DEFAULT FALSE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Contrat : statut d'acceptation et réponse du diplômé (RG-50 à RG-52).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Contrat' AND COLUMN_NAME = 'statutContrat'), 'ALTER TABLE Contrat ADD COLUMN statutContrat VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Contrat' AND COLUMN_NAME = 'dateReponse'), 'ALTER TABLE Contrat ADD COLUMN dateReponse DATE', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Contrat' AND COLUMN_NAME = 'motifRefus'), 'ALTER TABLE Contrat ADD COLUMN motifRefus VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Décrochage : auteur et motif du référentiel (RG-47).
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Decrochage' AND COLUMN_NAME = 'idAuteur'), 'ALTER TABLE Decrochage ADD COLUMN idAuteur VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Decrochage' AND COLUMN_NAME = 'motif'), 'ALTER TABLE Decrochage ADD COLUMN motif VARCHAR(255)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;
SET @sql = IF(NOT EXISTS(SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Decrochage' AND COLUMN_NAME = 'idMotifDecrochage'), 'ALTER TABLE Decrochage ADD COLUMN idMotifDecrochage VARCHAR(50)', 'SELECT 1');
PREPARE m FROM @sql; EXECUTE m; DEALLOCATE PREPARE m;

-- Galerie d'images d'une offre (RG-12).
CREATE TABLE IF NOT EXISTS offre_image (
    idImage   VARCHAR(50) PRIMARY KEY,
    chemin    VARCHAR(255) NOT NULL,
    dateAjout DATETIME,
    ordre     INT,
    idOffre   VARCHAR(50),
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre)
);

-- Lots de présélection (RG-31 à RG-34).
CREATE TABLE IF NOT EXISTS lot_preselection (
    idLot          VARCHAR(50) PRIMARY KEY,
    idOffre        VARCHAR(50),
    idAgent        VARCHAR(50),
    quota          INT,
    statut         VARCHAR(50),
    dateValidation DATE,
    FOREIGN KEY (idOffre) REFERENCES OffresStage(idOffre),
    FOREIGN KEY (idAgent) REFERENCES AgentFonea(idAgent)
);

CREATE TABLE IF NOT EXISTS ligne_lot (
    idLot         VARCHAR(50),
    idCandidature VARCHAR(50),
    PRIMARY KEY (idLot, idCandidature),
    FOREIGN KEY (idLot) REFERENCES lot_preselection(idLot),
    FOREIGN KEY (idCandidature) REFERENCES Candidature(idCandidature)
);

-- Entretiens planifiés par l'entreprise (RG-40).
CREATE TABLE IF NOT EXISTS entretien (
    idEntretien VARCHAR(50) PRIMARY KEY,
    dateHeure   DATETIME,
    statut      VARCHAR(50),
    idSelection VARCHAR(50),
    idAuteur    VARCHAR(50),
    motif       VARCHAR(255),
    FOREIGN KEY (idSelection) REFERENCES Selection(idSelection)
);

-- ==================== LOT 8 : NETTOYAGE RBAC ====================
-- Le rôle cible doit exister avant la réaffectation : la clé étrangère
-- Utilisateur.idRole → Role.idRole est vérifiée à chaque UPDATE.
INSERT INTO Role (idRole, codeRole, libelleRole)
SELECT 'ROL_AGENT_PRESELECTION', 'AGENT_PRESELECTION', 'Agent de présélection'
WHERE NOT EXISTS (SELECT 1 FROM Role WHERE idRole = 'ROL_AGENT_PRESELECTION');

-- Les comptes qui portaient le rôle transitoire passent agent de présélection
-- avant la suppression du rôle (RG-53, RG-55).
UPDATE Utilisateur SET idRole = 'ROL_AGENT_PRESELECTION' WHERE idRole = 'ROL_AGENT_FONEA';
DELETE FROM accorder WHERE idRole = 'ROL_AGENT_FONEA';
DELETE FROM Role WHERE idRole = 'ROL_AGENT_FONEA';

-- Retrait des alias de permissions : seuls les codes de la matrice subsistent.
DELETE FROM accorder WHERE idPermission IN (
    'PRM_CONVENTION_LIRE', 'PRM_CONVENTION_VALIDER', 'PRM_OFFRE_LIRE',
    'PRM_OFFRE_PUBLIER', 'PRM_CANDIDATURE_LIRE', 'PRM_STAGE_GERER',
    'PRM_STAGE_LIRE', 'PRM_INSERTION_FAIRE', 'PRM_REFERENTIEL_LIRE',
    'PRM_DIPLOME_CREER', 'PRM_ENTREPRISE_CREER'
);
DELETE FROM Permission WHERE idPermission IN (
    'PRM_CONVENTION_LIRE', 'PRM_CONVENTION_VALIDER', 'PRM_OFFRE_LIRE',
    'PRM_OFFRE_PUBLIER', 'PRM_CANDIDATURE_LIRE', 'PRM_STAGE_GERER',
    'PRM_STAGE_LIRE', 'PRM_INSERTION_FAIRE', 'PRM_REFERENTIEL_LIRE',
    'PRM_DIPLOME_CREER', 'PRM_ENTREPRISE_CREER'
);

-- ==================== VALEURS HÉRITÉES ====================
-- Lot 1 : BROUILLON/SUSPENDUE ne font plus partie de StatutConvention.
UPDATE Convention SET StatutConvention = 'ACTIVE'
WHERE StatutConvention IN ('BROUILLON', 'SUSPENDUE');

-- Lot 6 : une mise en stage naît directement EN_COURS.
UPDATE MiseEnStage SET StatutStage = 'EN_COURS'
WHERE StatutStage = 'EN_ATTENTE';
-- Ancienne graphie du statut terminé.
UPDATE MiseEnStage SET StatutStage = 'TERMINEE'
WHERE StatutStage = 'TERMINE';

