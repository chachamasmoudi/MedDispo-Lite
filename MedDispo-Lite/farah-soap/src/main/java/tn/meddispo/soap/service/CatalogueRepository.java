package tn.meddispo.soap.service;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import tn.meddispo.soap.model.Catalogue;
import tn.meddispo.soap.model.Medicament;

/** Charge catalogue.xml avec JAXB, en le validant d'abord avec catalogue.xsd. */
public class CatalogueRepository {
    private final Catalogue catalogue;

    public CatalogueRepository() {
        try {
            JAXBContext ctx = JAXBContext.newInstance(Catalogue.class);
            Unmarshaller u = ctx.createUnmarshaller();
            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = sf.newSchema(getClass().getResource("/catalogue.xsd"));
            u.setSchema(schema); // validation XSD au chargement
            catalogue = (Catalogue) u.unmarshal(getClass().getResourceAsStream("/catalogue.xml"));
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de charger le catalogue : " + e.getMessage(), e);
        }
    }

    public Medicament trouver(String codeAMM) {
        if (codeAMM == null) return null;
        return catalogue.medicaments.stream()
                .filter(m -> m.codeAMM.equalsIgnoreCase(codeAMM.trim()))
                .findFirst().orElse(null);
    }
}
