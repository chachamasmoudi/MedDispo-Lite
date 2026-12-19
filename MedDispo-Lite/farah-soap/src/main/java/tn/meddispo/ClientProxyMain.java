package tn.meddispo;

import tn.meddispo.client.MedDispoPort;
import tn.meddispo.client.MedDispoService;
import tn.meddispo.client.Medicament;
import tn.meddispo.client.MedicamentException;

public class ClientProxyMain {

    public static void main(String[] args) throws Exception {

        MedDispoPort port = new MedDispoService().getMedDispoPort();

        Medicament m = port.verifierMedicament("AMM-100001");

        System.out.println(
                m.getNom() + " "
                        + m.getDosage()
                        + " mg ("
                        + m.getForme()
                        + ")");

        System.out.println(
                "Dépannage 10 autorisé ? "
                        + port.verifierDisponibiliteDepannage(
                        "AMM-100001",
                        10));

        try {

            port.verifierMedicament("AMM-999999");

        } catch (MedicamentException e) {

            System.out.println(
                    "SOAP Fault : "
                            + e.getFaultInfo().getCode()
                            + " - "
                            + e.getFaultInfo().getDetail());
        }
    }
}