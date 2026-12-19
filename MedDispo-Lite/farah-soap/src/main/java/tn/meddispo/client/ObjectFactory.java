
package tn.meddispo.client;

import javax.xml.namespace.QName;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the tn.meddispo.client package. 
 * <p>An ObjectFactory allows you to programmatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private static final QName _MedicamentFault_QNAME = new QName("http://meddispo.tn/soap", "MedicamentFault");
    private static final QName _Medicament_QNAME = new QName("http://meddispo.tn/soap", "medicament");
    private static final QName _VerifierDisponibiliteDepannage_QNAME = new QName("http://meddispo.tn/soap", "verifierDisponibiliteDepannage");
    private static final QName _VerifierDisponibiliteDepannageResponse_QNAME = new QName("http://meddispo.tn/soap", "verifierDisponibiliteDepannageResponse");
    private static final QName _VerifierMedicament_QNAME = new QName("http://meddispo.tn/soap", "verifierMedicament");
    private static final QName _VerifierMedicamentResponse_QNAME = new QName("http://meddispo.tn/soap", "verifierMedicamentResponse");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: tn.meddispo.client
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link FaultInfo }
     * 
     * @return
     *     the new instance of {@link FaultInfo }
     */
    public FaultInfo createFaultInfo() {
        return new FaultInfo();
    }

    /**
     * Create an instance of {@link Medicament }
     * 
     * @return
     *     the new instance of {@link Medicament }
     */
    public Medicament createMedicament() {
        return new Medicament();
    }

    /**
     * Create an instance of {@link VerifierDisponibiliteDepannage }
     * 
     * @return
     *     the new instance of {@link VerifierDisponibiliteDepannage }
     */
    public VerifierDisponibiliteDepannage createVerifierDisponibiliteDepannage() {
        return new VerifierDisponibiliteDepannage();
    }

    /**
     * Create an instance of {@link VerifierDisponibiliteDepannageResponse }
     * 
     * @return
     *     the new instance of {@link VerifierDisponibiliteDepannageResponse }
     */
    public VerifierDisponibiliteDepannageResponse createVerifierDisponibiliteDepannageResponse() {
        return new VerifierDisponibiliteDepannageResponse();
    }

    /**
     * Create an instance of {@link VerifierMedicament }
     * 
     * @return
     *     the new instance of {@link VerifierMedicament }
     */
    public VerifierMedicament createVerifierMedicament() {
        return new VerifierMedicament();
    }

    /**
     * Create an instance of {@link VerifierMedicamentResponse }
     * 
     * @return
     *     the new instance of {@link VerifierMedicamentResponse }
     */
    public VerifierMedicamentResponse createVerifierMedicamentResponse() {
        return new VerifierMedicamentResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link FaultInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link FaultInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "MedicamentFault")
    public JAXBElement<FaultInfo> createMedicamentFault(FaultInfo value) {
        return new JAXBElement<>(_MedicamentFault_QNAME, FaultInfo.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Medicament }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Medicament }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "medicament")
    public JAXBElement<Medicament> createMedicament(Medicament value) {
        return new JAXBElement<>(_Medicament_QNAME, Medicament.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteDepannage }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteDepannage }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "verifierDisponibiliteDepannage")
    public JAXBElement<VerifierDisponibiliteDepannage> createVerifierDisponibiliteDepannage(VerifierDisponibiliteDepannage value) {
        return new JAXBElement<>(_VerifierDisponibiliteDepannage_QNAME, VerifierDisponibiliteDepannage.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteDepannageResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteDepannageResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "verifierDisponibiliteDepannageResponse")
    public JAXBElement<VerifierDisponibiliteDepannageResponse> createVerifierDisponibiliteDepannageResponse(VerifierDisponibiliteDepannageResponse value) {
        return new JAXBElement<>(_VerifierDisponibiliteDepannageResponse_QNAME, VerifierDisponibiliteDepannageResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierMedicament }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierMedicament }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "verifierMedicament")
    public JAXBElement<VerifierMedicament> createVerifierMedicament(VerifierMedicament value) {
        return new JAXBElement<>(_VerifierMedicament_QNAME, VerifierMedicament.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierMedicamentResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierMedicamentResponse }{@code >}
     */
    @XmlElementDecl(namespace = "http://meddispo.tn/soap", name = "verifierMedicamentResponse")
    public JAXBElement<VerifierMedicamentResponse> createVerifierMedicamentResponse(VerifierMedicamentResponse value) {
        return new JAXBElement<>(_VerifierMedicamentResponse_QNAME, VerifierMedicamentResponse.class, null, value);
    }

}
