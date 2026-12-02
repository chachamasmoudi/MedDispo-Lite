package tn.meddispo.rest.resource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import tn.meddispo.rest.model.Pharmacie;
import tn.meddispo.rest.model.Stock;
import tn.meddispo.rest.util.JpaUtil;

@Path("/pharmacies")
@Produces(MediaType.APPLICATION_JSON)
public class PharmacieResource {

    // Fabrique une réponse d'erreur JSON : {"status":404,"message":"..."}
    private static Response erreur(int status, String message) {
        return Response.status(status)
                .entity(Map.of("status", status, "message", message))
                .build();
    }

    // GET /api/pharmacies?ville=Sfax&medicament=2  -> pharmacies de la ville qui ont ce médicament en stock
    // GET /api/pharmacies?ville=Sfax               -> toutes les pharmacies de la ville
    @GET
    public List<Pharmacie> lister(@QueryParam("ville") String ville,
                                  @QueryParam("medicament") Long medId) {
        EntityManager em = JpaUtil.em();
        try {
            boolean avecVille = ville != null && !ville.isBlank();
            String jpql;
            if (medId != null) {
                jpql = "select distinct s.pharmacie from Stock s"
                        + " where s.medicament.id = :med and s.quantite > 0"
                        + (avecVille ? " and lower(s.pharmacie.ville) = :v" : "");
            } else {
                jpql = "select p from Pharmacie p where 1 = 1"
                        + (avecVille ? " and lower(p.ville) = :v" : "");
            }
            TypedQuery<Pharmacie> q = em.createQuery(jpql, Pharmacie.class);
            if (medId != null) q.setParameter("med", medId);
            if (avecVille) q.setParameter("v", ville.trim().toLowerCase());
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    // GET /api/pharmacies/1/stocks  -> le stock de la pharmacie 1
    @GET
    @Path("{id}/stocks")
    public Response stocks(@PathParam("id") Long id) {
        EntityManager em = JpaUtil.em();
        try {
            if (em.find(Pharmacie.class, id) == null) {
                return erreur(404, "Pharmacie " + id + " introuvable");
            }
            List<Stock> liste = em.createQuery(
                            "select s from Stock s where s.pharmacie.id = :p order by s.medicament.nom",
                            Stock.class)
                    .setParameter("p", id)
                    .getResultList();
            return Response.ok(liste).build();
        } finally {
            em.close();
        }
    }
}