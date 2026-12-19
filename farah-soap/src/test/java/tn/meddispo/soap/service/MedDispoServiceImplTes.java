package tn.meddispo.soap.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MedDispoServiceImplTest {

    private final MedDispoServiceImpl service = new MedDispoServiceImpl();

    @Test
    void medicamentConnu() throws Exception {
        assertEquals("Paracetamol", service.verifierMedicament("AMM-100001").nom);
    }

    @Test
    void medicamentInconnuLeveUnFault() {
        MedicamentException e = assertThrows(MedicamentException.class,
                () -> service.verifierMedicament("AMM-999999"));
        assertEquals("MEDICAMENT_INCONNU", e.getFaultInfo().code);
    }

    @Test
    void quantiteAutorisee() throws Exception {
        assertTrue(service.verifierDisponibiliteDepannage("AMM-100001", 10));
    }

    @Test
    void quantiteTropElevee() {
        MedicamentException e = assertThrows(MedicamentException.class,
                () -> service.verifierDisponibiliteDepannage("AMM-100001", 500));
        assertEquals("QUANTITE_TROP_ELEVEE", e.getFaultInfo().code);
    }

    @Test
    void quantiteInvalide() {
        MedicamentException e = assertThrows(MedicamentException.class,
                () -> service.verifierDisponibiliteDepannage("AMM-100001", 0));
        assertEquals("QUANTITE_INVALIDE", e.getFaultInfo().code);
    }
}
