package tn.meddispo.rest.resource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import tn.meddispo.rest.model.DepannageRequest;
import tn.meddispo.rest.model.Medicament;
import tn.meddispo.rest.model.Pharmacie;
import tn.meddispo.rest.model.PharmacieDispo;
import tn.meddispo.rest.model.Stock;
import tn.meddispo.rest.model.StockRequest;
import tn.meddispo.rest.util.JpaUtil;

@Path("/pharmacies")
@Produces(MediaType.APPLICATION_JSON)
public class PharmacieResource {

    @Context
    private UriInfo uriInfo;

    // Fabrique une réponse d'erreur JSON : {"status":404,"message":"..."}
    private static Response erreur(int status, String message) {
        return Response.status(status)
                .entity(Map.of("status", status, "message", message))
                .build();
    }

    // Retourne la ligne de stock (pharmacie, médicament) ou null si elle n'existe pas
    private static Stock trouverStock(EntityManager em, Long pharmacieId, Long medicamentId) {
        List<Stock> l = em.createQuery(
                        "select s from Stock s where s.pharmacie.id = :p and s.medicament.id = :m",
                        Stock.class)
                .setParameter("p", pharmacieId)
                .setParameter("m", medicamentId)
                .getResultList();
        return l.isEmpty() ? null : l.get(0);
    }

    // GET /api/pharmacies?ville=Sfax                         -> toutes les pharmacies de la région
    // GET /api/pharmacies?ville=Sfax&medicament=2            -> celles qui ont ce médicament EN STOCK (quantite > 0)
    // GET /api/pharmacies?medicament=2&ruptures=true         -> idem, ruptures (quantite = 0) comprises
    // GET /api/pharmacies?medicament=2&deGarde=true          -> seulement les pharmacies de garde
    // Avec "medicament", chaque élément contient en plus "quantite" (voir PharmacieDispo).
    @GET
    public Response lister(@QueryParam("ville") String ville,
                           @QueryParam("medicament") Long medId,
                           @QueryParam("deGarde") Boolean deGarde,
                           @QueryParam("ruptures") Boolean ruptures) {
        EntityManager em = JpaUtil.em();
        try {
            boolean avecVille = ville != null && !ville.isBlank();
            if (medId != null) {
                boolean avecRuptures = Boolean.TRUE.equals(ruptures);
                String jpql = "select s from Stock s where s.medicament.id = :med"
                        + (avecRuptures ? "" : " and s.quantite > 0")
                        + (avecVille ? " and lower(s.pharmacie.ville) = :v" : "")
                        + (deGarde != null ? " and s.pharmacie.deGarde = :g" : "")
                        + " order by s.quantite desc, s.pharmacie.nom";
                TypedQuery<Stock> q = em.createQuery(jpql, Stock.class);
                q.setParameter("med", medId);
                if (avecVille) q.setParameter("v", ville.trim().toLowerCase());
                if (deGarde != null) q.setParameter("g", deGarde);
                List<PharmacieDispo> liste = new ArrayList<>();
                for (Stock s : q.getResultList()) {
                    liste.add(new PharmacieDispo(s.pharmacie, s.quantite));
                }
                return Response.ok(liste).build();
            }
            String jpql = "select p from Pharmacie p where 1 = 1"
                    + (avecVille ? " and lower(p.ville) = :v" : "")
                    + (deGarde != null ? " and p.deGarde = :g" : "")
                    + " order by p.ville, p.nom";
            TypedQuery<Pharmacie> q = em.createQuery(jpql, Pharmacie.class);
            if (avecVille) q.setParameter("v", ville.trim().toLowerCase());
            if (deGarde != null) q.setParameter("g", deGarde);
            return Response.ok(q.getResultList()).build();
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

    // POST /api/pharmacies/1/stocks   corps : {"medicamentId":3,"quantite":10}
    @POST
    @Path("{id}/stocks")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response ajouterStock(@PathParam("id") Long id, StockRequest req) {
        // 1) Validation des entrées -> 400
        if (req == null || req.medicamentId == null || req.quantite == null || req.quantite < 0) {
            return erreur(400, "medicamentId et quantite (>= 0) sont obligatoires");
        }
        EntityManager em = JpaUtil.em();
        try {
            // 2) Ressources absentes -> 404
            Pharmacie p = em.find(Pharmacie.class, id);
            if (p == null) {
                return erreur(404, "Pharmacie " + id + " introuvable");
            }
            Medicament m = em.find(Medicament.class, req.medicamentId);
            if (m == null) {
                return erreur(404, "Médicament " + req.medicamentId + " introuvable");
            }
            // 3) Doublon -> 409
            if (trouverStock(em, id, req.medicamentId) != null) {
                return erreur(409, "Ce médicament est déjà en stock dans cette pharmacie : "
                        + "modifiez sa quantité avec PUT");
            }
            // 4) Création -> 201 + en-tête Location
            Stock s = new Stock();
            s.pharmacie = p;
            s.medicament = m;
            s.quantite = req.quantite;

            em.getTransaction().begin();
            em.persist(s);
            em.getTransaction().commit();

            return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(m.id)).build())
                    .entity(s)
                    .build();
        } catch (PersistenceException e) {
            // Contrainte de la base violée malgré les vérifications (ex. deux requêtes simultanées)
            return erreur(409, "Contrainte de la base violée : " + e.getMessage());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }
    // PUT /api/pharmacies/3/stocks/2   corps : {"quantite":15}
    @PUT
    @Path("{id}/stocks/{medId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifierStock(@PathParam("id") Long id,
                                  @PathParam("medId") Long medId,
                                  StockRequest req) {
        // 1) Validation -> 400 (seule la quantité est modifiable)
        if (req == null || req.quantite == null || req.quantite < 0) {
            return erreur(400, "quantite (>= 0) est obligatoire");
        }
        EntityManager em = JpaUtil.em();
        try {
            // 2) La ligne de stock doit exister -> sinon 404
            Stock s = trouverStock(em, id, medId);
            if (s == null) {
                return erreur(404, "Stock introuvable pour la pharmacie " + id
                        + " et le médicament " + medId);
            }
            // 3) Mise à jour dans une transaction -> 200
            em.getTransaction().begin();
            s.quantite = req.quantite;
            em.getTransaction().commit();
            return Response.ok(s).build();
        } catch (PersistenceException e) {
            return erreur(409, "Contrainte de la base violée : " + e.getMessage());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }
    // DELETE /api/pharmacies/3/stocks/2
    @DELETE
    @Path("{id}/stocks/{medId}")
    public Response supprimerStock(@PathParam("id") Long id,
                                   @PathParam("medId") Long medId) {
        EntityManager em = JpaUtil.em();
        try {
            // La ligne de stock doit exister -> sinon 404
            Stock s = trouverStock(em, id, medId);
            if (s == null) {
                return erreur(404, "Stock introuvable pour la pharmacie " + id
                        + " et le médicament " + medId);
            }
            em.getTransaction().begin();
            em.remove(s);
            em.getTransaction().commit();
            // 204 : suppression réussie, pas de corps
            return Response.noContent().build();
        } catch (PersistenceException e) {
            return erreur(409, "Suppression impossible : " + e.getMessage());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    // Comme trouverStock, mais verrouille la ligne (écriture) : deux dépannages simultanés ne peuvent
    // pas dépenser deux fois le même stock. À appeler dans une transaction déjà ouverte.
    private static Stock trouverStockVerrouille(EntityManager em, Long pharmacieId, Long medicamentId) {
        TypedQuery<Stock> q = em.createQuery(
                "select s from Stock s where s.pharmacie.id = :p and s.medicament.id = :m", Stock.class);
        q.setParameter("p", pharmacieId);
        q.setParameter("m", medicamentId);
        q.setLockMode(LockModeType.PESSIMISTIC_WRITE);
        List<Stock> l = q.getResultList();
        return l.isEmpty() ? null : l.get(0);
    }

    // POST /api/pharmacies/1/depannages   corps : {"destinationId":7,"medicamentId":1,"quantite":10}
    // La pharmacie 1 envoie 10 unités du médicament 1 à la pharmacie 7 : son stock baisse, celui de
    // la destination monte (ligne créée si besoin). Tout se passe dans UNE transaction : tout ou rien.
    // La limite par médicament fixée par le catalogue officiel (SOAP) est vérifiée par le front avant l'appel.
    @POST
    @Path("{id}/depannages")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response depanner(@PathParam("id") Long id, DepannageRequest req) {
        // 1) Validation des entrées -> 400
        if (req == null || req.destinationId == null || req.medicamentId == null
                || req.quantite == null || req.quantite <= 0) {
            return erreur(400, "destinationId, medicamentId et quantite (> 0) sont obligatoires");
        }
        if (id.equals(req.destinationId)) {
            return erreur(400, "La pharmacie destinataire doit être différente de la pharmacie source");
        }
        EntityManager em = JpaUtil.em();
        try {
            // 2) Ressources absentes -> 404
            Pharmacie source = em.find(Pharmacie.class, id);
            if (source == null) {
                return erreur(404, "Pharmacie " + id + " introuvable");
            }
            Pharmacie destination = em.find(Pharmacie.class, req.destinationId);
            if (destination == null) {
                return erreur(404, "Pharmacie destinataire " + req.destinationId + " introuvable");
            }
            Medicament m = em.find(Medicament.class, req.medicamentId);
            if (m == null) {
                return erreur(404, "Médicament " + req.medicamentId + " introuvable");
            }

            em.getTransaction().begin();
            Stock sSource = trouverStockVerrouille(em, id, req.medicamentId);
            if (sSource == null) {
                return erreur(404, source.nom + " n'a pas ce médicament en stock");
            }
            // 3) Stock insuffisant -> 409
            if (sSource.quantite < req.quantite) {
                return erreur(409, "Stock insuffisant : " + source.nom + " ne possède que "
                        + sSource.quantite + " unité(s) de " + m.nom);
            }
            // 4) Transfert : on retire à la source, on ajoute à la destination (création si absente)
            Stock sDest = trouverStockVerrouille(em, req.destinationId, req.medicamentId);
            sSource.quantite -= req.quantite;
            if (sDest == null) {
                sDest = new Stock();
                sDest.pharmacie = destination;
                sDest.medicament = m;
                sDest.quantite = req.quantite;
                em.persist(sDest);
            } else {
                sDest.quantite += req.quantite;
            }
            em.getTransaction().commit();
            return Response.ok(Map.of("source", sSource, "destination", sDest)).build();
        } catch (PersistenceException e) {
            return erreur(409, "Dépannage impossible : " + e.getMessage());
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }
}
