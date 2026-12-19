package tn.meddispo.soap;

public class XPathDemo {
    public static void main(String[] args) throws Exception {
        RequetesXPath requetes = RequetesXPath.depuisCatalogue();
        System.out.println("Laboratoire Adwya : " + requetes.parLaboratoire("Adwya"));
        System.out.println("Forme GELULE      : " + requetes.parForme("GELULE"));
        System.out.println("Dosage >= 500 mg  : " + requetes.parDosageMin(500));
    }
}