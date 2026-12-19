package tn.meddispo.soap;

import jakarta.xml.ws.Endpoint;
import tn.meddispo.soap.service.MedDispoServiceImpl;

/** Étape "publication" du cycle de vie. */
public class ServerMain {
    public static void main(String[] args) {
        String url = "http://localhost:8081/meddispo/soap";
        Endpoint.publish(url, new MedDispoServiceImpl());
        System.out.println("Service SOAP publié. WSDL : " + url + "?wsdl");
    }
}
