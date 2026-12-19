

# MedDispo Lite


https://github.com/user-attachments/assets/b26720b7-563a-470c-b464-cbee17c0af20



Application de consultation de la disponibilité des médicaments dans les pharmacies en Tunisie.
Projet universitaire en binôme – Architecture SOA et services web. **Données fictives uniquement.**

## Structure du dépôt

| Dossier | Responsable | Contenu |
|---|---|---|
| `farah-soap/` | Farah (Membre 1) | XML, XSD, XPath, service SOAP (JAX-WS/JAXB) : catalogue officiel des médicaments |
| `aicha-rest/` | Aicha (Membre 2) | MySQL, service REST (Jersey, JPA/Hibernate) : pharmacies et stocks |
| `frontend/` | Farah | Pages HTML/CSS/JS (espace patient, espace pharmacien, fiche médicament) + mini-serveur Node |
| `tools/` | – | `generate_seed.py` : génère le SQL, le catalogue XML et les données de démo à partir d'une seule source |

Chaque dossier de service contient son propre README avec les instructions d'installation.

## Les données

24 gouvernorats (toute la Tunisie), 56 pharmacies, 30 médicaments, plus de 800 lignes de stock (dont environ 14 % de ruptures).
Les codes AMM du catalogue XML (SOAP) et de la table `medicament` (REST) sont identiques : c'est ce qui permet au front de croiser les deux services.

Pour modifier le jeu de données, éditer `tools/generate_seed.py` puis le relancer depuis la racine du dépôt :

```
python tools/generate_seed.py
```

## Lancer l'application (dans cet ordre)

1. **Base MySQL** : exécuter `aicha-rest/sql/meddispo.sql` (voir `aicha-rest/README.md`).
2. **Service REST** : compiler (`mvn clean package`) et déployer `meddispo-rest.war` dans Tomcat 10.1 (port 8080).
3. **Service SOAP** : dans `farah-soap`, `mvn exec:java -Dexec.mainClass=tn.meddispo.soap.ServerMain` (port 8081).
4. **Front-end** : dans `frontend`, `node server.js`, puis ouvrir http://localhost:3000.

Sans backend, ajouter `?mock=1` à l'URL (par exemple `http://localhost:3000/pages/patient.html?mock=1`) lance une démo hors ligne avec les mêmes données ; `?mock=0` revient au mode réel.

## Règles métier

- **Disponibilité** : un médicament est *Disponible* dans une pharmacie si sa quantité est supérieure à 0, en *Rupture* si elle vaut 0. Le patient peut filtrer par région et par pharmacies de garde.
- **Dépannage** : une pharmacie peut envoyer du stock d'un médicament à une autre pharmacie. Le service SOAP (catalogue officiel) fixe le maximum autorisé par médicament ; le service REST vérifie que la pharmacie possède assez de stock, puis retire la quantité à la source et l'ajoute à la destination dans une seule transaction (tout ou rien).
