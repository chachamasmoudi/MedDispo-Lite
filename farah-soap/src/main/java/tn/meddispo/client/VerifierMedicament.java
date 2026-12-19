
package tn.meddispo.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour verifierMedicament complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="verifierMedicament">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="codeAMM" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "verifierMedicament", propOrder = {
    "codeAMM"
})
public class VerifierMedicament {

    protected String codeAMM;

    /**
     * Obtient la valeur de la propriété codeAMM.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodeAMM() {
        return codeAMM;
    }

    /**
     * Définit la valeur de la propriété codeAMM.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodeAMM(String value) {
        this.codeAMM = value;
    }

}
