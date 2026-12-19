# MedDispo Lite – Service REST (`aicha-rest`)

Dans cette partie du projet, j'ai développé le service REST de MedDispo Lite, l'application qui permet de savoir quelle pharmacie possède un médicament en stock en Tunisie. Le service s'appuie sur une base MySQL et a été réalisé pour le mini-projet « Architecture SOA et services web » (LSI3, Faculté des Sciences de Sfax, 2026-2027), en binôme avec Farah qui s'occupe du XML, du service SOAP et du front-end.


## Technologies utilisées

Java 17, Maven, Jersey 3.1.5 (JAX-RS) avec Jackson pour le JSON, Jakarta Persistence avec Hibernate, MySQL 8.0, Tomcat 10.1 et Postman pour les tests.

## Ce qu'il faut avoir installé

- JDK 17
- Maven
- MySQL 8.0 (serveur démarré)
- Tomcat 10.1 (il faut bien la version 10.1 car j'utilise Jakarta EE, Tomcat 9 ne fonctionne pas)

## Installation

### 1. Créer la base de données

Le script `sql/meddispo.sql` crée la base `meddispo`, ses 3 tables (`pharmacie`, `medicament`, `stock`) et un jeu de test : 56 pharmacies réparties dans les 24 gouvernorats de Tunisie, 30 médicaments et plus de 800 lignes de stock. Ce fichier est généré par `tools/generate_seed.py` (à la racine du dépôt) : pour changer les données, modifier le script plutôt que le SQL.

```
mysql -u <utilisateur> -p --default-character-set=utf8mb4 < sql/meddispo.sql
```

L'option `--default-character-set=utf8mb4` garantit que les accents (Béja, Gabès, Médenine, Kébili…) sont bien enregistrés. Avec MySQL Workbench, ouvrir le fichier et l'exécuter tel quel.

Attention : le script commence par un `DROP TABLE`. Si on le relance, toutes les modifications faites pendant les tests sont effacées et la base revient à son état de départ. C'est utile pour repartir propre avant une démonstration.

### 2. Configurer la connexion à MySQL

Je n'ai mis ni identifiant ni mot de passe dans `persistence.xml`, pour ne rien publier sur GitHub. L'identifiant et le mot de passe du compte MySQL sont transmis à l'application au démarrage de Tomcat, par un script de déploiement local que je garde en dehors du dépôt. Il faut donc créer sa propre configuration locale avec son compte MySQL (jamais dans un fichier versionné), puis démarrer Tomcat avec elle.

### 3. Compiler

Depuis le dossier `aicha-rest` :

```
mvn clean package
```

Cette commande génère `target/meddispo-rest.war`. Le dossier `target/` n'est pas versionné dans Git.

### 4. Déployer

Je copie `meddispo-rest.war` dans le dossier `webapps` de Tomcat, puis je démarre Tomcat. L'application est alors disponible sous le contexte `/meddispo-rest`.

### 5. Vérifier que ça fonctionne

Ouvrir dans le navigateur :

```
http://localhost:8080/meddispo-rest/api/medicaments
```

On doit voir la liste des 10 médicaments en JSON. La première requête après un démarrage est lente (environ 20 secondes chez moi), probablement à cause de l'initialisation d'Hibernate. Je fais donc toujours une requête de chauffe avant de tester ou de filmer une démonstration.

## L'API

URL de base : `http://localhost:8080/meddispo-rest/api`. Les entrées et les sorties sont en JSON.

| Méthode | URL | Corps / paramètres | Codes |
|---|---|---|---|
| GET | `/medicaments` | `?nom=` (partie du nom, casse ignorée, optionnel) | 200 |
| GET | `/pharmacies` | `?ville=` (région), `?medicament=` (id), `?ruptures=true`, `?deGarde=true\|false` ; optionnels et combinables | 200 |
| GET | `/pharmacies/{id}/stocks` | – | 200, 404 |
| POST | `/pharmacies/{id}/stocks` | `{"medicamentId":3,"quantite":10}` | 201, 400, 404, 409 |
| PUT | `/pharmacies/{id}/stocks/{medId}` | `{"quantite":15}` | 200, 400, 404 |
| DELETE | `/pharmacies/{id}/stocks/{medId}` | – | 204, 404 |
| POST | `/pharmacies/{id}/depannages` | `{"destinationId":7,"medicamentId":1,"quantite":10}` | 200, 400, 404, 409 |

Quelques précisions :

- Le paramètre `ville` désigne le gouvernorat (24 valeurs : Ariana, Béja, Ben Arous… Zaghouan) ; la casse est ignorée.
- Le paramètre `medicament` est un identifiant numérique. Quand on l'utilise, chaque pharmacie renvoyée contient en plus sa `quantite` pour ce médicament, les plus fournies d'abord. Par défaut seules les pharmacies dont la quantité est supérieure à 0 sont renvoyées ; avec `ruptures=true`, celles en rupture (quantité 0) sont incluses aussi.
- Sans `medicament`, la réponse est la liste des pharmacies (sans quantité), triées par région puis par nom.
- Une `quantite` égale à 0 signifie que le médicament est en rupture.
- En écriture, je contrôle dans cet ordre : 400 (corps invalide), puis 404 (ressource absente), puis 409 (doublon), puis la réussite.
- Un stock est unique pour un couple pharmacie / médicament : créer un doublon donne un 409.
- **Dépannage** (`POST /pharmacies/{id}/depannages`) : la pharmacie `{id}` envoie `quantite` unités d'un médicament à la pharmacie `destinationId`. Contrôles dans cet ordre : 400 (champs manquants, quantité ≤ 0, source = destination), 404 (pharmacie, destinataire, médicament ou stock source absent), 409 (stock source insuffisant), puis succès. Le stock de la source baisse, celui de la destination monte (la ligne est créée si la destination n'avait pas ce médicament), le tout dans une seule transaction avec verrou sur la ligne de stock : si une étape échoue, rien n'est modifié. La limite par médicament du catalogue officiel (SOAP) n'est pas vérifiée ici : c'est le front-end qui interroge le service SOAP avant d'appeler cette route.

### Format des erreurs

Les erreurs 400, 404 et 409 sont renvoyées en JSON, y compris quand le corps de la requête est illisible (JSON cassé, champ inconnu, valeur du mauvais type) :

```json
{ "status": 404, "message": "Pharmacie 99 introuvable" }
```

Deux cas ne sont pas en JSON : une URL inconnue ou un identifiant non numérique (par exemple `/pharmacies/abc/stocks`) donne un 404 en page HTML de Tomcat, et une méthode non prévue donne un 405 en HTML. Le front-end doit donc accepter aussi ces réponses.

## Organisation du code

Tout est dans le package `tn.meddispo.rest` :

| Emplacement | Rôle |
|---|---|
| `config/RestApp` | Application JAX-RS, chemin `/api` |
| `util/JpaUtil` | Fournit l'`EntityManager` (un par requête, fermé à la fin) |
| `model/` | Entités JPA `Pharmacie`, `Medicament`, `Stock`, et `StockRequest` et `DepannageRequest` pour le corps des requêtes, `PharmacieDispo` (pharmacie + quantité) pour la réponse de `GET /pharmacies?medicament=` |
| `resource/PharmacieResource` | Endpoints des pharmacies, des stocks et des dépannages |
| `resource/MedicamentResource` | Recherche de médicaments |
| `resource/JsonSyntaxeMapper`, `resource/JsonMappingMapper` | `ExceptionMapper` qui renvoient un 400 en JSON quand le corps est illisible |

## Tests

J'ai testé toutes les routes avec Postman. La collection est dans `postman/MedDispo-REST.postman_collection.json`. Elle couvre la recherche de médicaments, les filtres sur les pharmacies, la création, la modification et la suppression de stocks, le doublon, les ressources introuvables, les valeurs invalides (quantité négative, nulle, absente) et les corps JSON invalides.

Pour les rejouer :

1. Relancer `sql/meddispo.sql` pour repartir de la base de départ.
2. Importer la collection dans Postman (Import).
3. Vérifier que la variable `baseUrl` vaut `http://localhost:8080/meddispo-rest/api`.
4. Exécuter les requêtes dans l'ordre et comparer avec les codes du tableau ci-dessus.

Cas à ajouter à la collection pour le dépannage et les quantités (avec la base de départ) :

| Requête | Résultat attendu |
|---|---|
| `GET /pharmacies?medicament=1&ruptures=true&ville=Sfax` | 200, 2 pharmacies (Centrale 50, El Amel 30) avec leur `quantite` |
| `GET /pharmacies?medicament=1&deGarde=true` | 200, uniquement des pharmacies de garde |
| `POST /pharmacies/1/depannages` `{"destinationId":2,"medicamentId":1,"quantite":10}` | 200 ; stock de la pharmacie 1 : 50 → 40 ; pharmacie 2 : 30 → 40 |
| `POST /pharmacies/1/depannages` `{"destinationId":2,"medicamentId":1,"quantite":999}` | 409, stock insuffisant |
| `POST /pharmacies/1/depannages` `{"destinationId":1,"medicamentId":1,"quantite":5}` | 400, source = destination |
| `POST /pharmacies/1/depannages` `{"destinationId":99,"medicamentId":1,"quantite":5}` | 404, pharmacie destinataire introuvable |
| `POST /pharmacies/1/depannages` `{"destinationId":2,"medicamentId":1,"quantite":0}` | 400, quantité ≤ 0 |