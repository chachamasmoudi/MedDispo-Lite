package tn.meddispo.rest.resource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import tn.meddispo.rest.model.Medicament;
import tn.meddispo.rest.util.JpaUtil;

@Path("/medicaments")
@Produces(MediaType.APPLICATION_JSON)
public class MedicamentResource {

    // GET /api/medicaments?nom=para
    @GET
    public List<Medicament> rechercher(@QueryParam("nom") String nom) {
        EntityManager em = JpaUtil.em();
        try {
            boolean filtre = nom != null && !nom.isBlank();
            String jpql = "select m from Medicament m"
                    + (filtre ? " where lower(m.nom) like :n" : "")
                    + " order by m.nom";
            TypedQuery<Medicament> q = em.createQuery(jpql, Medicament.class);
            if (filtre) {
                q.setParameter("n", "%" + nom.trim().toLowerCase() + "%");
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}