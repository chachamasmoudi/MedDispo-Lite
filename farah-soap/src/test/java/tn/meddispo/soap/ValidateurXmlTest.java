package tn.meddispo.soap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidateurXmlTest {

    @Test
    void catalogueValideEstAccepte() {
        assertTrue(ValidateurXml.valider("src/main/resources/catalogue.xml"));
    }

    @Test
    void catalogueAvecMauvaisCodeAmmEstRefuse() {
        assertFalse(ValidateurXml.valider("src/test/resources/catalogue-invalide.xml"));
    }
}