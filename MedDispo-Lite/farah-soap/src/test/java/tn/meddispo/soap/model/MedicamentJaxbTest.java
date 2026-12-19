package tn.meddispo.soap.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.xml.bind.JAXBContext;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

class MedicamentJaxbTest {

    @Test
    void serialisationPuisDeserialisation() throws Exception {
        Medicament m = new Medicament();
        m.codeAMM = "AMM-100001";
        m.nom = "Paracetamol";
        m.dosage = 500;
        m.forme = "COMPRIME";
        m.laboratoire = "Adwya";
        m.generique = true;
        m.quantiteMaxDepannage = 20;

        JAXBContext ctx = JAXBContext.newInstance(Medicament.class);
        StringWriter sortie = new StringWriter();
        ctx.createMarshaller().marshal(m, sortie);
        String xml = sortie.toString();
        assertTrue(xml.contains("<codeAMM>AMM-100001</codeAMM>"));

        Medicament relu = (Medicament) ctx.createUnmarshaller().unmarshal(new StringReader(xml));
        assertEquals("Paracetamol", relu.nom);
        assertEquals(500, relu.dosage);
        assertEquals(20, relu.quantiteMaxDepannage);
    }

    @Test
    void chargeLeCatalogueComplet() throws Exception {
        JAXBContext ctx = JAXBContext.newInstance(Catalogue.class);
        Catalogue c = (Catalogue) ctx.createUnmarshaller()
                .unmarshal(getClass().getResourceAsStream("/catalogue.xml"));
        assertEquals(30, c.medicaments.size());
        assertEquals("Paracetamol", c.medicaments.get(0).nom);
        assertEquals("AMM-100030", c.medicaments.get(29).codeAMM);
    }
}