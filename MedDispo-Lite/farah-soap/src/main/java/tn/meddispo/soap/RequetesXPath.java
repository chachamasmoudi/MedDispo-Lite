package tn.meddispo.soap;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

/** Phase 3 : trois recherches XPath (JAXP) dans catalogue.xml. */
public class RequetesXPath {

    private final Document document;

    public RequetesXPath(InputStream xml) throws Exception {
        this.document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml);
    }

    public static RequetesXPath depuisCatalogue() throws Exception {
        return new RequetesXPath(RequetesXPath.class.getResourceAsStream("/catalogue.xml"));
    }

    /** Requête 1 : médicaments d'un laboratoire. */
    public List<String> parLaboratoire(String laboratoire) throws XPathExpressionException {
        return noms("//medicament[laboratoire=$valeur]/nom", laboratoire);
    }

    /** Requête 2 : médicaments d'une forme pharmaceutique. */
    public List<String> parForme(String forme) throws XPathExpressionException {
        return noms("//medicament[forme=$valeur]/nom", forme);
    }

    /** Requête 3 : médicaments dont le dosage est supérieur ou égal à un minimum. */
    public List<String> parDosageMin(int dosageMin) throws XPathExpressionException {
        return noms("//medicament[dosage >= $valeur]/nom", (double) dosageMin);
    }

    private List<String> noms(String expression, Object valeur) throws XPathExpressionException {
        XPath xpath = XPathFactory.newInstance().newXPath();
        xpath.setXPathVariableResolver(nom -> valeur);
        NodeList noeuds = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
        List<String> resultat = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength(); i++) {
            resultat.add(noeuds.item(i).getTextContent());
        }
        return resultat;
    }
}