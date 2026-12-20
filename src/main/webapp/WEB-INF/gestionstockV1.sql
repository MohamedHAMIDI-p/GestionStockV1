CREATE DATABASE IF NOT EXISTS gestionstockV1  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
use gestionstockv1;
commit;
CREATE TABLE category (  idCategory   INT AUTO_INCREMENT PRIMARY KEY,  nomCategory  VARCHAR(100) NOT NULL) ENGINE=InnoDB;
commit;
CREATE TABLE fournisseur (  idFournisseur   INT AUTO_INCREMENT PRIMARY KEY,  nomFournisseur  VARCHAR(100) NOT NULL) ENGINE=InnoDB;
commit;
CREATE TABLE article (  idArticle      INT AUTO_INCREMENT PRIMARY KEY,  codeArticle    VARCHAR(50)  NOT NULL UNIQUE,  designation    VARCHAR(200) NOT NULL,  idCategory     INT NOT NULL,  idFournisseur  INT NOT NULL,  CONSTRAINT fk_article_category    FOREIGN KEY (idCategory)    REFERENCES category(idCategory),  CONSTRAINT fk_article_fournisseur    FOREIGN KEY (idFournisseur) REFERENCES fournisseur(idFournisseur)) ENGINE=InnoDB;
commit;
INSERT INTO category (nomCategory) VALUES ('Boissons'), ('Alimentaire'), ('Hygiène');
commit;
INSERT INTO fournisseur (nomFournisseur) VALUES ('Fournisseur A'), ('Fournisseur B');
commit;
INSERT INTO article (codeArticle, designation, idCategory, idFournisseur) VALUES  ('ART001', 'Eau minérale 1.5L', 1, 1),  ('ART002', 'Jus d''orange 1L',  1, 2),  ('ART003', 'Savon liquide',     3, 1);
commit;
select * from article;
select * from fournisseur;
select * from category;

USE gestionstockV1;
DESCRIBE fournisseur;
ALTER TABLE fournisseur ADD COLUMN prenomFournisseur    VARCHAR(100) NULL;
ALTER TABLE fournisseur ADD COLUMN cnuf    VARCHAR(20) NULL;
 
 
ALTER TABLE fournisseur
  ADD COLUMN telephoneFournisseur VARCHAR(30)  NULL,
  ADD COLUMN codePostal           VARCHAR(10)  NULL,
  ADD COLUMN villeFournisseur     VARCHAR(100) NULL,
  ADD COLUMN mailFournisseur      VARCHAR(150) NULL,
  ADD COLUMN rib                  VARCHAR(34)  NULL,
  ADD COLUMN dateCreation         DATETIME     NULL,
  ADD COLUMN dateModification     DATETIME     NULL;
  
  
  ALTER TABLE article
  ADD COLUMN prixAchatArticle DECIMAL(12,2) NOT NULL DEFAULT 0,
  ADD COLUMN prixVenteArticle DECIMAL(12,2) NOT NULL DEFAULT 0,
  ADD COLUMN prixRevient      DECIMAL(12,2) NOT NULL DEFAULT 0,
  ADD COLUMN tvaArticle       TINYINT       NOT NULL DEFAULT 20;
  
  
  
  USE gestionstockV1;
  
  --    Cette colonne n'est modifiée que par l'enregistrement d'un mouvement.
  ALTER TABLE article
  ADD COLUMN stockActuel INT NOT NULL DEFAULT 0;
  
  
  
  CREATE TABLE mouvement (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  idArticle      INT          NOT NULL,
  typeMouvement  VARCHAR(30)  NOT NULL,      -- RECEPTION, VENTE, RETOUR_ENTREE, RETOUR_SORTIE, CORRECTION_PLUS, CORRECTION_MOINS
  variation      INT          NOT NULL,      -- signée : +entrée, -sortie
  motif          VARCHAR(30)  NULL,          -- corrections seulement : VOL, CASSE, PEREMPTION...
  idFournisseur  INT          NULL,          -- réception et retour fournisseur seulement
  reference      VARCHAR(50)  NULL,          -- n° de bon de réception, de facture, de retour...
  commentaire    VARCHAR(255) NULL,          -- obligatoire pour les corrections
  dateMouvement  DATETIME     NOT NULL,
  CONSTRAINT fk_mouvement_article     FOREIGN KEY (idArticle)     REFERENCES article(id),
  CONSTRAINT fk_mouvement_fournisseur FOREIGN KEY (idFournisseur) REFERENCES fournisseur(id),
  INDEX idx_mouvement_article_date (idArticle, dateMouvement)
) ENGINE=InnoDB;

--Contrôle de cohérence : doit ne renvoyer aucune ligne.


SELECT a.id, a.codeArticle, a.stockActuel, COALESCE(SUM(m.variation), 0) AS stockCalcule
FROM article a
LEFT JOIN mouvement m ON m.idArticle = a.id
GROUP BY a.id, a.codeArticle, a.stockActuel
HAVING a.stockActuel <> COALESCE(SUM(m.variation), 0);

-- creation de vue pour les movement :

CREATE VIEW v_mouvement AS
SELECT m.*,
       ABS(m.variation) AS quantite,
       CASE WHEN m.variation > 0 THEN 'ENTREE' ELSE 'SORTIE' END AS sens
FROM mouvement m;

SELECT id, typeMouvement, quantite, sens, reference FROM v_mouvement WHERE idArticle = 14;

SELECT a.codeArticle, m.typeMouvement,a.prixAchatArticle,a.prixVenteArticle,a.stockActuel,a.tvaArticle,
f.cnuf,f.prenomFournisseur,f.nomFournisseur, m.dateMouvement
FROM mouvement m,article a,fournisseur f
WHERE m.idArticle = a.id and m.idFournisseur=f.id;

SELECT a.codeArticle, m.typeMouvement,a.prixAchatArticle,a.prixVenteArticle,a.stockActuel,a.tvaArticle,
f.cnuf,f.prenomFournisseur,f.nomFournisseur, m.dateMouvement
FROM mouvement m,article a,fournisseur f
WHERE m.idArticle = a.id and m.idFournisseur=f.id;

SELECT m.id, m.typeMouvement, m.variation, m.motif, m.reference, m.commentaire, 
m.dateMouvement, f.nomFournisseur,f.cnuf
FROM mouvement m 
JOIN article a ON a.id = m.idArticle 
LEFT JOIN fournisseur f ON m.idFournisseur = f.id 
WHERE a.codeArticle ='ART002'
ORDER BY m.dateMouvement DESC, m.id DESC;
  

SELECT m.id, m.typeMouvement, m.variation, m.motif, m.reference, m.commentaire,
       m.dateMouvement, f.nomFournisseur
FROM mouvement m
LEFT JOIN fournisseur f ON m.idFournisseur = f.id
WHERE m.idArticle = (SELECT id FROM article WHERE codeArticle = 'ART014')
ORDER BY m.dateMouvement DESC, m.id DESC;

-- Table des clients
  CREATE TABLE client (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  codeClient      VARCHAR(20)  NOT NULL UNIQUE,
  nomClient       VARCHAR(100) NOT NULL,
  prenomClient    VARCHAR(100) NOT NULL,
  telephoneClient VARCHAR(30)  NULL,
  AdresseClient VARCHAR(30)  NULL,
  dateCreation    DATETIME     NOT NULL
) ENGINE=InnoDB;


INSERT INTO client (codeClient, nomClient, prenomClient, dateCreation)
VALUES ('COMPTOIR', 'Client comptoir','Client comptoir', NOW());

INSERT INTO client (codeClient, nomClient, prenomClient, telephoneClient, dateCreation) VALUES
  ('C001', 'HAMIDI','HAMZA', '0500000011', NOW()),
  ('C002', 'HAMIDI','ABDELHADI', '0500000012', NOW()),
  ('C003', 'HAMIDI','MOHAMED', '0500000012', NOW());
  
  
  ALTER TABLE mouvement
  ADD COLUMN idClient INT NULL,
  ADD CONSTRAINT fk_mouvement_client FOREIGN KEY (idClient) REFERENCES client(id);
  
  
  
  ALTER TABLE mouvement
  ADD COLUMN idClient INT NULL,
  ADD CONSTRAINT fk_mouvement_client FOREIGN KEY (idClient) REFERENCES client(id);
  
  UPDATE mouvement
  SET idClient = (SELECT id FROM client WHERE codeClient = 'COMPTOIR')
  WHERE typeMouvement IN ('VENTE', 'RETOUR_ENTREE', 'vente', 'retourEntre');

  
-- pour l'emplacemnt de l'article on doit modifier la table category 
-- adapter par date debut et date fin de la sturcter category

  ALTER TABLE category
ADD COLUMN codeCategory VARCHAR(50) NULL,
ADD COLUMN parent_id INT NULL,
ADD COLUMN dateDebutValidite DATE NULL,
ADD COLUMN dateFinValidite DATE NULL,
ADD COLUMN dateCreation DATETIME DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN dateModification DATETIME DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP;
    
    
    ALTER TABLE category
ADD CONSTRAINT fk_category_parent
FOREIGN KEY (parent_id) REFERENCES category(id);

--Règle 1 : la date de début ne doit pas être postérieure à la date de fin.
--Règle 2 : une catégorie ne peut pas être utilisée avant sa date de début.
--Règle 3 : une catégorie ne peut pas être utilisée après sa date de fin.
--Règle 4 : une catégorie enfant ne doit pas avoir une période de validité dépassant celle de son parent.

-- Visualisation de ta structure
--P00 - RACINE
--P01 Alimentaire
--P0101 Produits frais
--P010101 Produits laitiers
--P0102 Produits non frais
--P04 Épicerie
--P05 Hygiène

SELECT
    enfant.id,
    enfant.codeCategory,
    enfant.nomCategory,
    parent.nomCategory AS categorieParent,
    enfant.parent_id
FROM category enfant
LEFT JOIN category parent
ON enfant.parent_id = parent.id
ORDER BY enfant.id;
