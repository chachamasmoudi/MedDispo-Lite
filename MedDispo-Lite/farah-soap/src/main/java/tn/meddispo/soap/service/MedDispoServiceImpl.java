package tn.meddispo.soap.service;

import jakarta.jws.WebService;
import tn.meddispo.soap.model.Medicament;

@WebService(endpointInterface = "tn.meddispo.soap.service.MedDispoPort",
        serviceName = "MedDispoService", portName = "MedDispoPort",
        targetNamespace = "http://meddispo.tn/soap")
public class MedDispoServiceImpl implements MedDispoPort {

    private final CatalogueRepository repo = new CatalogueRepository();

    @Override
    public Medicament verifierMedicament(String codeAMM) throws MedicamentException {
        Medicament m = repo.trouver(codeAMM);
        if (m == null) {
            throw new MedicamentException("Médicament inconnu : " + codeAMM,
                    new FaultInfo("MEDICAMENT_INCONNU", "Le code AMM '" + codeAMM + "' n'existe pas dans le catalogue officiel."));
        }
        return m;
    }

    @Override
    public boolean verifierDisponibiliteDepannage(String codeAMM, int quantite) throws MedicamentException {
        if (quantite <= 0) {
            throw new MedicamentException("Quantité invalide",
                    new FaultInfo("QUANTITE_INVALIDE", "La quantité doit être strictement positive."));
        }
        Medicament m = verifierMedicament(codeAMM);
        if (quantite > m.quantiteMaxDepannage) {
            throw new MedicamentException("Quantité trop élevée",
                    new FaultInfo("QUANTITE_TROP_ELEVEE",
                            "Maximum autorisé pour un dépannage de " + m.nom + " : " + m.quantiteMaxDepannage));
        }
        return true;
    }
}
