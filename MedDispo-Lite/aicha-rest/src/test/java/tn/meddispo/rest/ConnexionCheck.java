package tn.meddispo.rest;

import jakarta.persistence.EntityManager;
import tn.meddispo.rest.model.Pharmacie;
import tn.meddispo.rest.util.JpaUtil;

public class ConnexionCheck {
    public static void main(String[] args) {
        EntityManager em = JpaUtil.em();
        try {
            long pharmacies = em.createQuery("select count(p) from Pharmacie p", Long.class).getSingleResult();
            long stocks = em.createQuery("select count(s) from Stock s", Long.class).getSingleResult();
            Pharmacie p = em.find(Pharmacie.class, 1L);
            System.out.println("Pharmacies : " + pharmacies);
            System.out.println("Stocks : " + stocks);
            System.out.println("Pharmacie 1 : " + p.nom + " (" + p.ville + ")");
        } finally {
            em.close();
            JpaUtil.close();
        }
    }
}