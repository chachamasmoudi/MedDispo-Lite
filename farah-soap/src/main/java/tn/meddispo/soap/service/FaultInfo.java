package tn.meddispo.soap.service;

import jakarta.xml.bind.annotation.*;

/** Détail transporté dans le SOAP Fault. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FaultInfo")
public class FaultInfo {
    public String code;
    public String detail;

    public FaultInfo() { }

    public FaultInfo(String code, String detail) {
        this.code = code;
        this.detail = detail;
    }
}
