#!/usr/bin/env python3
"""
Génère, à partir d'UNE seule source de vérité, les trois fichiers de données de MedDispo Lite :

  - aicha-rest/sql/meddispo.sql                        (base MySQL du service REST)
  - farah-soap/src/main/resources/catalogue.xml        (catalogue du service SOAP)
  - frontend/js/regions.js                             (liste des 24 gouvernorats du filtre « Région »)
  - frontend/js/mock-data.js                           (mode démo hors ligne : ?mock=1)

Les codes AMM sont identiques partout : c'est ce qui permet au front de croiser REST et SOAP.
Toutes les données sont FICTIVES. Les 10 premiers médicaments et les 5 premières pharmacies
(avec leurs 20 lignes de stock) sont ceux de la version d'origine : leurs identifiants ne changent pas.

Usage (depuis la racine du dépôt) :   python tools/generate_seed.py
"""
import json
import random
import unicodedata
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent

# ---------------------------------------------------------------- médicaments
# (nom, dosage, forme, laboratoire, générique, quantité max de dépannage)
MEDICAMENTS = [
    # --- les 10 d'origine (ne pas modifier l'ordre : les ids 1 à 10 sont utilisés ailleurs) ---
    ("Paracetamol", 500, "COMPRIME", "Adwya", True, 20),
    ("Amoxicilline", 1000, "GELULE", "Medis", True, 10),
    ("Ibuprofene", 400, "COMPRIME", "Saiph", True, 15),
    ("Metformine", 850, "COMPRIME", "Unimed", True, 30),
    ("Amlodipine", 5, "COMPRIME", "Adwya", False, 30),
    ("Omeprazole", 20, "GELULE", "Medis", True, 14),
    ("Salbutamol", 2, "SIROP", "Saiph", False, 5),
    ("Ceftriaxone", 1000, "INJECTABLE", "Unimed", True, 6),
    ("Diclofenac", 1, "POMMADE", "Adwya", True, 5),
    ("Atorvastatine", 20, "COMPRIME", "Medis", False, 30),
    # --- 20 nouveaux ---
    ("Aspirine", 500, "COMPRIME", "Medis", True, 20),
    ("Azithromycine", 500, "COMPRIME", "Saiph", True, 6),
    ("Ciprofloxacine", 500, "COMPRIME", "Unimed", True, 10),
    ("Loratadine", 10, "COMPRIME", "Adwya", True, 15),
    ("Cetirizine", 10, "COMPRIME", "Medis", True, 15),
    ("Lansoprazole", 30, "GELULE", "Saiph", True, 14),
    ("Furosemide", 40, "COMPRIME", "Unimed", True, 20),
    ("Bisoprolol", 5, "COMPRIME", "Adwya", False, 30),
    ("Ramipril", 5, "COMPRIME", "Medis", False, 30),
    ("Pantoprazole", 40, "COMPRIME", "Saiph", True, 14),
    ("Gentamicine", 80, "INJECTABLE", "Unimed", True, 6),
    ("Dexamethasone", 4, "INJECTABLE", "Adwya", True, 6),
    ("Ambroxol", 15, "SIROP", "Saiph", True, 5),
    ("Amoxicilline-Clavulanate", 1000, "COMPRIME", "Medis", True, 10),
    ("Vitamine C", 500, "COMPRIME", "Adwya", True, 30),
    ("Hydrocortisone", 1, "POMMADE", "Medis", True, 5),
    ("Miconazole", 2, "POMMADE", "Unimed", True, 5),
    ("Cefixime", 100, "SIROP", "Saiph", True, 5),
    ("Metoprolol", 100, "COMPRIME", "Unimed", True, 30),
    ("Simvastatine", 20, "COMPRIME", "Medis", True, 30),
]

# ---------------------------------------------------------------- régions
# Les 24 gouvernorats de Tunisie : (nom, indicatif téléphonique fictif, nombre de pharmacies)
GOUVERNORATS = [
    ("Ariana", "70", 3), ("Béja", "78", 2), ("Ben Arous", "79", 3), ("Bizerte", "72", 3),
    ("Gabès", "75", 2), ("Gafsa", "76", 2), ("Jendouba", "78", 2), ("Kairouan", "77", 2),
    ("Kasserine", "77", 2), ("Kébili", "75", 2), ("Le Kef", "78", 2), ("Mahdia", "73", 2),
    ("La Manouba", "71", 2), ("Médenine", "75", 2), ("Monastir", "73", 3), ("Nabeul", "72", 3),
    ("Sfax", "74", 3), ("Sidi Bouzid", "76", 2), ("Siliana", "78", 2), ("Sousse", "73", 3),
    ("Tataouine", "75", 2), ("Tozeur", "76", 2), ("Tunis", "71", 3), ("Zaghouan", "72", 2),
]

# Les 5 pharmacies d'origine (ids 1 à 5) : (nom, ville, téléphone, de garde)
PHARMACIES_ORIGINE = [
    ("Pharmacie Centrale", "Sfax", "74000001", False),
    ("Pharmacie El Amel", "Sfax", "74000002", True),
    ("Pharmacie Ibn Sina", "Tunis", "71000003", False),
    ("Pharmacie Hammam", "Sousse", "73000004", False),
    ("Pharmacie Ennour", "Sfax", "74000005", False),
]
# Stock d'origine (pharmacie, médicament, quantité) : 20 lignes, inchangées
STOCK_ORIGINE = [
    (1, 1, 50), (1, 2, 0), (1, 4, 12), (1, 5, 8),
    (2, 1, 30), (2, 2, 15), (2, 3, 20), (2, 6, 10),
    (3, 1, 100), (3, 4, 0), (3, 7, 6), (3, 8, 4),
    (4, 3, 25), (4, 5, 0), (4, 9, 9), (4, 10, 14),
    (5, 4, 40), (5, 5, 22), (5, 10, 0), (5, 6, 7),
]

# Noms fictifs pour les nouvelles pharmacies (génériques, sans lien avec de vraies officines)
NOMS = [
    "du Centre", "Les Oliviers", "Al Yasmine", "La Médina", "Ezzahra", "Ettaamir", "Al Majd", "Ennasr",
    "Bab Bhar", "Les Jasmins", "Al Wafa", "El Manar", "La Corniche", "Ibn Khaldoun", "Ennakhil", "Essalam",
    "El Ons", "Al Baraka", "Les Palmiers", "El Mouna", "Du Marché", "Al Amane", "Ezzitouna", "Carthage Santé",
    "El Houda", "Les Arcades", "Al Fath", "Du Port", "Ennadhour", "El Ghazala", "Al Andalous", "Des Sources",
    "El Bassatine", "Al Karama", "Ennajah", "Les Pins", "Al Chifa", "El Amen", "Du Lac", "Al Iman",
    "Echems", "Les Dunes", "El Faouz", "Du Souk", "Al Hikma", "Erriadh", "El Maamoun", "Les Remparts",
    "Al Qods", "Du Stade", "El Izdihar", "Bir Lahmar", "Hay Ennour", "Ennajma", "Du Phare", "El Ouns",
]

RNG = random.Random(2026)  # graine fixe : on obtient toujours exactement les mêmes données


def construire_pharmacies():
    """Retourne la liste [(id, nom, ville, tel, de_garde)] et les gouvernorats dans l'ordre."""
    pharmacies = [(i + 1, *p) for i, p in enumerate(PHARMACIES_ORIGINE)]
    deja = {}
    for _, _, ville, _, _ in pharmacies:
        deja[ville] = deja.get(ville, 0) + 1
    noms = [f"Pharmacie {n}" for n in NOMS]
    RNG.shuffle(noms)
    prochain_id = len(pharmacies) + 1
    for ville, indicatif, total in GOUVERNORATS:
        # une pharmacie de garde par région au minimum
        a_garde = any(p[2] == ville and p[4] for p in pharmacies)
        for _ in range(total - deja.get(ville, 0)):
            garde = False
            if not a_garde:
                garde, a_garde = True, True
            tel = f"{indicatif}000{prochain_id:03d}"
            pharmacies.append((prochain_id, noms.pop(), ville, tel, garde))
            prochain_id += 1
    return pharmacies


def construire_stock(pharmacies):
    """Stock d'origine + 12 à 18 médicaments par nouvelle pharmacie, environ 15 % en rupture."""
    stock = list(STOCK_ORIGINE)
    for pid, _, _, _, _ in pharmacies[len(PHARMACIES_ORIGINE):]:
        n = RNG.randint(12, 18)
        # le paracétamol (id 1) est présent presque partout : c'est le médicament de démonstration
        meds = set(RNG.sample(range(1, len(MEDICAMENTS) + 1), n))
        meds.add(1)
        for mid in sorted(meds):
            if mid == 1:
                q = RNG.choice([0, 25, 40, 60, 80]) if pid % 11 == 0 else RNG.choice([20, 35, 50, 70, 90])
            else:
                q = 0 if RNG.random() < 0.15 else RNG.choice([3, 5, 8, 10, 12, 15, 20, 25, 30, 40, 60])
            stock.append((pid, mid, q))
    return stock


def verifier(pharmacies, stock):
    """Garde-fous : on s'arrête si les données sont incohérentes."""
    assert len(GOUVERNORATS) == 24, "la Tunisie compte 24 gouvernorats"
    villes = {p[2] for p in pharmacies}
    assert villes == {g[0] for g in GOUVERNORATS}, "toutes les régions doivent avoir une pharmacie"
    assert len({p[1] for p in pharmacies}) == len(pharmacies), "noms de pharmacies uniques"
    assert len({(s[0], s[1]) for s in stock}) == len(stock), "un seul stock par (pharmacie, médicament)"
    for mid in range(1, len(MEDICAMENTS) + 1):
        dispo = sum(1 for s in stock if s[1] == mid and s[2] > 0)
        assert dispo >= 5, f"médicament {mid} trop rare ({dispo} pharmacies)"
    for ville, _, _ in GOUVERNORATS:
        assert any(s[1] == 1 and s[2] > 0 and next(p for p in pharmacies if p[0] == s[0])[2] == ville
                   for s in stock), f"pas de paracétamol disponible en {ville}"
    assert len({p[3] for p in pharmacies}) == len(pharmacies), "téléphones uniques"
    assert len(MEDICAMENTS) <= 99


def sans_accents(s):
    """Clé de tri alphabétique français : Béja se classe comme Beja (avant Ben Arous)."""
    return unicodedata.normalize("NFD", s).encode("ascii", "ignore").decode().lower()


def code_amm(i):
    return f"AMM-{100000 + i}"


def q(s):
    return "'" + s.replace("'", "''") + "'"


def ecrire_sql(pharmacies, stock):
    L = []
    L.append("-- MedDispo : création de la base + jeu de test (données FICTIVES)")
    L.append("-- Fichier généré par tools/generate_seed.py : modifier le script, pas ce fichier.")
    L.append(f"-- {len(GOUVERNORATS)} gouvernorats, {len(pharmacies)} pharmacies, {len(MEDICAMENTS)} médicaments, {len(stock)} lignes de stock.")
    L.append("SET NAMES utf8mb4;  -- accents corrects (Béja, Gabès, Médenine, Kébili...)")
    L.append("CREATE DATABASE IF NOT EXISTS meddispo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;")
    L.append("USE meddispo;")
    L.append("")
    L.append("DROP TABLE IF EXISTS stock;")
    L.append("DROP TABLE IF EXISTS medicament;")
    L.append("DROP TABLE IF EXISTS pharmacie;")
    L.append("")
    L.append("""CREATE TABLE pharmacie (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  ville VARCHAR(60) NOT NULL,   -- gouvernorat (24 en Tunisie)
  telephone VARCHAR(20),
  de_garde BOOLEAN NOT NULL DEFAULT FALSE,
  INDEX idx_pharmacie_ville (ville)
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
""")
    L.append("-- Pharmacies : une ou plusieurs par gouvernorat (ids 1 à 5 = jeu d'origine)")
    L.append("INSERT INTO pharmacie (nom, ville, telephone, de_garde) VALUES")
    L.append(",\n".join(f" ({q(p[1])}, {q(p[2])}, {q(p[3])}, {'TRUE' if p[4] else 'FALSE'})" for p in pharmacies) + ";")
    L.append("")
    L.append("-- Mêmes codes que catalogue.xml (projet SOAP)")
    L.append("INSERT INTO medicament (code_amm, nom, dosage, forme) VALUES")
    L.append(",\n".join(f" ({q(code_amm(i + 1))}, {q(m[0])}, {m[1]}, {q(m[2])})" for i, m in enumerate(MEDICAMENTS)) + ";")
    L.append("")
    L.append("-- Stocks (quantite = 0 : rupture). Les 20 premières lignes sont celles du jeu d'origine.")
    L.append("INSERT INTO stock (pharmacie_id, medicament_id, quantite) VALUES")
    L.append(",\n".join(f" ({s[0]},{s[1]},{s[2]})" for s in stock) + ";")
    (RACINE / "aicha-rest/sql/meddispo.sql").write_text("\n".join(L) + "\n", encoding="utf-8", newline="\n")


def ecrire_xml():
    L = ['<?xml version="1.0" encoding="UTF-8"?>',
         "<!-- Données FICTIVES à des fins pédagogiques -->",
         "<catalogue>"]
    for i, (nom, dosage, forme, labo, gen, mx) in enumerate(MEDICAMENTS, start=1):
        L.append("    <medicament>")
        L.append(f"        <codeAMM>{code_amm(i)}</codeAMM><nom>{nom}</nom><dosage>{dosage}</dosage><forme>{forme}</forme>")
        L.append(f"        <laboratoire>{labo}</laboratoire><generique>{'true' if gen else 'false'}</generique><quantiteMaxDepannage>{mx}</quantiteMaxDepannage>")
        L.append("    </medicament>")
    L.append("</catalogue>")
    (RACINE / "farah-soap/src/main/resources/catalogue.xml").write_text("\n".join(L) + "\n", encoding="utf-8", newline="\n")


def ecrire_mock(pharmacies, stock):
    data = {
        "m": [{"id": i, "codeAMM": code_amm(i), "nom": m[0], "dosage": m[1], "forme": m[2],
               "laboratoire": m[3], "generique": m[4], "max": m[5]} for i, m in enumerate(MEDICAMENTS, start=1)],
        "p": [{"id": p[0], "nom": p[1], "ville": p[2], "telephone": p[3], "deGarde": p[4]} for p in pharmacies],
        "s": [{"id": i, "ph": s[0], "md": s[1], "q": s[2]} for i, s in enumerate(stock, start=1)],
    }
    txt = ("// Données fictives du mode démo (?mock=1). Fichier généré par tools/generate_seed.py : ne pas modifier à la main.\n"
           "const MOCK_DATA = " + json.dumps(data, ensure_ascii=False, separators=(",", ":")) + ";\n")
    (RACINE / "frontend/js/mock-data.js").write_text(txt, encoding="utf-8", newline="\n")
    regions = ("// Les 24 gouvernorats de Tunisie (filtre « Région »). Fichier généré par tools/generate_seed.py.\n"
               "const REGIONS = " + json.dumps(sorted((g[0] for g in GOUVERNORATS), key=sans_accents), ensure_ascii=False) + ";\n")
    (RACINE / "frontend/js/regions.js").write_text(regions, encoding="utf-8", newline="\n")


if __name__ == "__main__":
    ph = construire_pharmacies()
    st = construire_stock(ph)
    verifier(ph, st)
    ecrire_sql(ph, st)
    ecrire_xml()
    ecrire_mock(ph, st)
    print(f"OK : {len(GOUVERNORATS)} régions, {len(ph)} pharmacies, {len(MEDICAMENTS)} médicaments, {len(st)} lignes de stock")
