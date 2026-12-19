
package tn.meddispo.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour verifierDisponibiliteDepannageResponse complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="verifierDisponibiliteDepannageResponse">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="autorise" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "verifierDisponibiliteDepannageResponse", propOrder = {
    "autorise"
})
public class VerifierDisponibiliteDepannageResponse {

    protected boolean autorise;

    /**
     * Obtient la valeur de la propriété autorise.
     * 
     */
    public boolean isAutorise() {
        return autorise;
    }

    /**
     * Définit la valeur de la propriété autorise.
     * 
     */
    public void setAutorise(boolean value) {
        this.autorise = value;
    }

}
