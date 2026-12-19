package tn.meddispo.soap.model;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "catalogue")
@XmlAccessorType(XmlAccessType.FIELD)
public class Catalogue {
    @XmlElement(name = "medicament")
    public List<Medicament> medicaments = new ArrayList<>();
}
