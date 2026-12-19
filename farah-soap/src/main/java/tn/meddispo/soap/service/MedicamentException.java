package tn.meddispo.soap.service;

import jakarta.xml.ws.WebFault;

/** Exception métier -> SOAP Fault (visible dans le WSDL). */
@WebFault(name = "MedicamentFault", targetNamespace = "http://meddispo.tn/soap")
public class MedicamentException extends Exception {
    private final FaultInfo faultInfo;

    public MedicamentException(String message, FaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public MedicamentException(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public FaultInfo getFaultInfo() {
        return faultInfo;
    }
}
