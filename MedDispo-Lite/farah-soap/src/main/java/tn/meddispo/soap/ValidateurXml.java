package tn.meddispo.soap;

import java.io.File;
import java.io.IOException;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;

/** Phase 2 : valide un document XML par rapport à catalogue.xsd avec JAXP. */
public class ValidateurXml {

    /** Retourne true si le fichier XML respecte catalogue.xsd, false sinon. */
    public static boolean valider(String cheminXml) {
        try {
            SchemaFactory usine = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = usine.newSchema(ValidateurXml.class.getResource("/catalogue.xsd"));
            Validator validateur = schema.newValidator();
            validateur.validate(new StreamSource(new File(cheminXml)));
            System.out.println("[VALIDE]   " + cheminXml);
            return true;
        } catch (SAXException e) {
            System.out.println("[INVALIDE] " + cheminXml + " -> " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.out.println("[ERREUR]   Fichier illisible : " + cheminXml + " -> " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        String chemin = args.length > 0 ? args[0] : "farah-soap/src/main/resources/catalogue.xml";
        valider(chemin);
    }
}