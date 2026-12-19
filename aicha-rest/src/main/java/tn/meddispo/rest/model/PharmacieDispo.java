package tn.meddispo.rest.model;

/**
 * Une pharmacie vue sous l'angle d'UN médicament précis : réponse de
 * GET /api/pharmacies?medicament={id}. quantite = 0 signifie "rupture".
 */
public class PharmacieDispo {
    public Long id;
    public String nom;
    public String ville;
    public String telephone;
    public boolean deGarde;
    public int quantite;

    public PharmacieDispo() { }

    public PharmacieDispo(Pharmacie p, int quantite) {
        this.id = p.id;
        this.nom = p.nom;
        this.ville = p.ville;
        this.telephone = p.telephone;
        this.deGarde = p.deGarde;
        this.quantite = quantite;
    }
}
