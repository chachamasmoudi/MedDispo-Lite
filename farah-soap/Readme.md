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
- `catalogue.xml` / `catalogue.xsd` : 10 médicaments, validation (code AMM, dosage > 0, forme).
- `RequetesXPath` : recherche par laboratoire, forme pharmaceutique et dosage.
- `Medicament`, `Catalogue` : modèle JAXB.
- `MedDispoPort` / `MedDispoServiceImpl` : opérations `verifierMedicament` et `verifierDisponibiliteDepannage`.
- `MedicamentException` + `FaultInfo` : erreurs métier transmises en SOAP Fault.
- `tn.meddispo.client` : proxy généré avec wsimport.


## Intégration avec la partie REST (Aicha)
Le REST appelle ce service avec l'URL du WSDL ci-dessus (port 8081).