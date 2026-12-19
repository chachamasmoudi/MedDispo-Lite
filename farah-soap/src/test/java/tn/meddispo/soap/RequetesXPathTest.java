package tn.meddispo.soap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RequetesXPathTest {

    @Test
    void rechercheParLaboratoire() throws Exception {
        assertEquals(List.of("Paracetamol", "Amlodipine", "Diclofenac", "Loratadine", "Bisoprolol", "Dexamethasone", "Vitamine C"),
                RequetesXPath.depuisCatalogue().parLaboratoire("Adwya"));
    }

    @Test
    void rechercheParForme() throws Exception {
        assertEquals(List.of("Amoxicilline", "Omeprazole", "Lansoprazole"),
                RequetesXPath.depuisCatalogue().parForme("GELULE"));
    }

    @Test
    void rechercheParDosageMinimum() throws Exception {
        assertEquals(List.of("Paracetamol", "Amoxicilline", "Metformine", "Ceftriaxone", "Aspirine", "Azithromycine",
                        "Ciprofloxacine", "Amoxicilline-Clavulanate", "Vitamine C"),
                RequetesXPath.depuisCatalogue().parDosageMin(500));
    }

    @Test
    void laboratoireInconnuDonneListeVide() throws Exception {
        assertTrue(RequetesXPath.depuisCatalogue().parLaboratoire("Inconnu").isEmpty());
    }
}