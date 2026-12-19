package tn.meddispo.soap.model;

import jakarta.xml.bind.annotation.*;

/** Objet métier échangé en XML grâce à JAXB. */
@XmlRootElement(name = "medicament")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"codeAMM", "nom", "dosage", "forme", "laboratoire", "generique", "quantiteMaxDepannage"})
public class Medicament {
    public String codeAMM;
    public String nom;
    public int dosage;
    public String forme;
    public String laboratoire;
    public boolean generique;
    public int quantiteMaxDepannage;

    public Medicament() { }

    @Override
    public String toString() {
        return codeAMM + " | " + nom + " " + dosage + " mg | " + forme + " | " + laboratoire
                + " | max dépannage = " + quantiteMaxDepannage;
    }
}
