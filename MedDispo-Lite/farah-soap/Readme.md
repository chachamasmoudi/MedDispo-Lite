# MedDispo Lite – Partie SOAP (Farah)

Service SOAP de vérification des médicaments. Données **fictives**.

## Technologies
Java (JDK 25, compilation au niveau Java 17), Maven, Jakarta XML Web Services (JAX-WS), JAXB, XML/XSD, XPath (JAXP), JUnit 5, SoapUI.

## Lancer
```bash
mvn compile
mvn test
mvn exec:java -Dexec.mainClass=tn.meddispo.soap.ServerMain     # publie le service
mvn exec:java -Dexec.mainClass=tn.meddispo.soap.XPathDemo      # requêtes XPath
```
WSDL : http://localhost:8081/meddispo/soap?wsdl

## Contenu
- `catalogue.xml` / `catalogue.xsd` : 30 médicaments (fichier généré par `tools/generate_seed.py`, mêmes codes AMM que la base MySQL), validation (code AMM, dosage > 0, forme, quantité max de dépannage entre 1 et 100).
- `RequetesXPath` : recherche par laboratoire, forme pharmaceutique et dosage.
- `Medicament`, `Catalogue` : modèle JAXB.
- `MedDispoPort` / `MedDispoServiceImpl` : opérations `verifierMedicament` et `verifierDisponibiliteDepannage`.
- `MedicamentException` + `FaultInfo` : erreurs métier transmises en SOAP Fault.
- `tn.meddispo.client` : proxy généré avec wsimport.


## Intégration avec la partie REST (Aicha)
C'est le front-end (`frontend/js/soap.js`, via le relais `/soap` de `frontend/server.js`) qui appelle ce service sur le port 8081 :
- `verifierMedicament` affiche la fiche « catalogue officiel » d'un médicament (laboratoire, générique, maximum de dépannage) ;
- `verifierDisponibiliteDepannage` autorise ou refuse un dépannage entre pharmacies, avant que le service REST ne transfère le stock.