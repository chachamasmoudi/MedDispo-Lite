
package tn.meddispo.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour verifierMedicamentResponse complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="verifierMedicamentResponse">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="medicament" type="{http://meddispo.tn/soap}medicament" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "verifierMedicamentResponse", propOrder = {
    "medicament"
})
public class VerifierMedicamentResponse {

    protected Medicament medicament;

    /**
     * Obtient la valeur de la propriété medicament.
     * 
     * @return
     *     possible object is
     *     {@link Medicament }
     *     
     */
    public Medicament getMedicament() {
        return medicament;
    }

    /**
     * Définit la valeur de la propriété medicament.
     * 
     * @param value
     *     allowed object is
     *     {@link Medicament }
     *     
     */
    public void setMedicament(Medicament value) {
        this.medicament = value;
    }

}
