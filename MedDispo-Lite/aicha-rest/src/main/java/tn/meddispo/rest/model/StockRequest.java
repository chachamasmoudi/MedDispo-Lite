package tn.meddispo.rest.model;

/** Corps JSON attendu par POST /api/pharmacies/{id}/stocks */
public class StockRequest {
    public Long medicamentId;   // obligatoire
    public Integer quantite;    // obligatoire, >= 0
}