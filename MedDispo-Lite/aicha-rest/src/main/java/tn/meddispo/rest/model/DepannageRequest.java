package tn.meddispo.rest.model;

/** Corps JSON attendu par POST /api/pharmacies/{id}/depannages (la pharmacie {id} envoie du stock). */
public class DepannageRequest {
    public Long destinationId;  // obligatoire : pharmacie qui reçoit
    public Long medicamentId;   // obligatoire
    public Integer quantite;    // obligatoire, > 0
}
