-- MedDispo : création de la base + jeu de test (données FICTIVES)
CREATE DATABASE IF NOT EXISTS meddispo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE meddispo;

DROP TABLE IF EXISTS stock;
DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS pharmacie;

CREATE TABLE pharmacie (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  ville VARCHAR(60) NOT NULL,
  telephone VARCHAR(20),
  de_garde BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE medicament (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code_amm VARCHAR(10) NOT NULL UNIQUE,
  nom VARCHAR(100) NOT NULL,
  dosage INT NOT NULL CHECK (dosage > 0),
  forme VARCHAR(20) NOT NULL
);

CREATE TABLE stock (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  pharmacie_id BIGINT NOT NULL,
  medicament_id BIGINT NOT NULL,
  quantite INT NOT NULL CHECK (quantite >= 0),
  CONSTRAINT fk_stock_pharmacie FOREIGN KEY (pharmacie_id) REFERENCES pharmacie(id),
  CONSTRAINT fk_stock_medicament FOREIGN KEY (medicament_id) REFERENCES medicament(id),
  CONSTRAINT uq_stock UNIQUE (pharmacie_id, medicament_id)
);

INSERT INTO pharmacie (nom, ville, telephone, de_garde) VALUES
 ('Pharmacie Centrale', 'Sfax', '74000001', FALSE),
 ('Pharmacie El Amel', 'Sfax', '74000002', TRUE),
 ('Pharmacie Ibn Sina', 'Tunis', '71000003', FALSE),
 ('Pharmacie Hammam', 'Sousse', '73000004', FALSE),
 ('Pharmacie Ennour', 'Sfax', '74000005', FALSE);

-- mêmes codes que catalogue.xml (projet SOAP)
INSERT INTO medicament (code_amm, nom, dosage, forme) VALUES
 ('AMM-100001', 'Paracetamol', 500, 'COMPRIME'),
 ('AMM-100002', 'Amoxicilline', 1000, 'GELULE'),
 ('AMM-100003', 'Ibuprofene', 400, 'COMPRIME'),
 ('AMM-100004', 'Metformine', 850, 'COMPRIME'),
 ('AMM-100005', 'Amlodipine', 5, 'COMPRIME'),
 ('AMM-100006', 'Omeprazole', 20, 'GELULE'),
 ('AMM-100007', 'Salbutamol', 2, 'SIROP'),
 ('AMM-100008', 'Ceftriaxone', 1000, 'INJECTABLE'),
 ('AMM-100009', 'Diclofenac', 1, 'POMMADE'),
 ('AMM-100010', 'Atorvastatine', 20, 'COMPRIME');

INSERT INTO stock (pharmacie_id, medicament_id, quantite) VALUES
 (1,1,50),(1,2,0),(1,4,12),(1,5,8),
 (2,1,30),(2,2,15),(2,3,20),(2,6,10),
 (3,1,100),(3,4,0),(3,7,6),(3,8,4),
 (4,3,25),(4,5,0),(4,9,9),(4,10,14),
 (5,4,40),(5,5,22),(5,10,0),(5,6,7);
