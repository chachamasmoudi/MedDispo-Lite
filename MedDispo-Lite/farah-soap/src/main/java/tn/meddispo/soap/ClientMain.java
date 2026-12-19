package tn.meddispo.soap;

import jakarta.xml.ws.Service;
import java.net.URL;
import javax.xml.namespace.QName;
import tn.meddispo.soap.service.MedDispoPort;
import tn.meddispo.soap.service.MedicamentException;

/**
 * Client : proxy dynamique construit à partir du WSDL.
 * (Alternative : générer les classes avec wsimport, voir README.)
 * Lancer d'abord ServerMain.
 */
public class ClientMain {
    public static void main(String[] args) throws Exception {
        URL wsdl = new URL("http://localhost:8081/meddispo/soap?wsdl");
        QName service = new QName("http://meddispo.tn/soap", "MedDispoService");
        MedDispoPort port = Service.create(wsdl, service).getPort(MedDispoPort.class);

        System.out.println(port.verifierMedicament("AMM-100001"));
        System.out.println("Dépannage 10 x AMM-100001 autorisé ? " + port.verifierDisponibiliteDepannage("AMM-100001", 10));

        try {
            port.verifierMedicament("AMM-999999");
        } catch (MedicamentException e) {
            System.out.println("SOAP Fault : " + e.getMessage() + " -> " + e.getFaultInfo().code);
        }
        try {
            port.verifierDisponibiliteDepannage("AMM-100001", 500);
        } catch (MedicamentException e) {
            System.out.println("SOAP Fault : " + e.getMessage() + " -> " + e.getFaultInfo().detail);
        }
    }
}
