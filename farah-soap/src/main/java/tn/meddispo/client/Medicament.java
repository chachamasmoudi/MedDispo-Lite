
package tn.meddispo.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour medicament complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="medicament">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="codeAMM" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="nom" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="dosage" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         <element name="forme" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="laboratoire" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="generique" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         <element name="quantiteMaxDepannage" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "medicament", propOrder = {
    "codeAMM",
    "nom",
    "dosage",
    "forme",
    "laboratoire",
    "generique",
    "quantiteMaxDepannage"
})
public class Medicament {

    protected String codeAMM;
    protected String nom;
    protected int dosage;
    protected String forme;
    protected String laboratoire;
    protected boolean generique;
    protected int quantiteMaxDepannage;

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

    /**
     * Obtient la valeur de la propriété nom.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNom() {
        return nom;
    }

    /**
     * Définit la valeur de la propriété nom.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNom(String value) {
        this.nom = value;
    }

    /**
     * Obtient la valeur de la propriété dosage.
     * 
     */
    public int getDosage() {
        return dosage;
    }

    /**
     * Définit la valeur de la propriété dosage.
     * 
     */
    public void setDosage(int value) {
        this.dosage = value;
    }

    /**
     * Obtient la valeur de la propriété forme.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getForme() {
        return forme;
    }

    /**
     * Définit la valeur de la propriété forme.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setForme(String value) {
        this.forme = value;
    }

    /**
     * Obtient la valeur de la propriété laboratoire.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getLaboratoire() {
        return laboratoire;
    }

    /**
     * Définit la valeur de la propriété laboratoire.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setLaboratoire(String value) {
        this.laboratoire = value;
    }

    /**
     * Obtient la valeur de la propriété generique.
     * 
     */
    public boolean isGenerique() {
        return generique;
    }

    /**
     * Définit la valeur de la propriété generique.
     * 
     */
    public void setGenerique(boolean value) {
        this.generique = value;
    }

    /**
     * Obtient la valeur de la propriété quantiteMaxDepannage.
     * 
     */
    public int getQuantiteMaxDepannage() {
        return quantiteMaxDepannage;
    }

    /**
     * Définit la valeur de la propriété quantiteMaxDepannage.
     * 
     */
    public void setQuantiteMaxDepannage(int value) {
        this.quantiteMaxDepannage = value;
    }

}
