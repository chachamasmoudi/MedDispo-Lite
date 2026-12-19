package tn.meddispo.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.meddispo.soap.model.Medicament;

/** Contrat du service (Service Endpoint Interface). Le WSDL est généré à partir de lui. */
@WebService(name = "MedDispoPort", targetNamespace = "http://meddispo.tn/soap")
public interface MedDispoPort {

    @WebMethod
    @WebResult(name = "medicament")
    Medicament verifierMedicament(@WebParam(name = "codeAMM") String codeAMM) throws MedicamentException;

    @WebMethod
    @WebResult(name = "autorise")
    boolean verifierDisponibiliteDepannage
            (@WebParam(name = "codeAMM") String codeAMM,
                                      @WebParam(name = "quantite") int quantite) throws MedicamentException;
}
