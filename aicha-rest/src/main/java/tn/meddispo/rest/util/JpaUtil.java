package tn.meddispo.rest.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {
    private static EntityManagerFactory emf;

    // Lit d'abord -DNOM=valeur, puis la variable d'environnement NOM, sinon la valeur par défaut
    private static String config(String nom, String defaut) {
        String valeur = System.getProperty(nom);
        if (valeur == null) {
            valeur = System.getenv(nom);
        }
        return valeur != null ? valeur : defaut;
    }

    public static synchronized EntityManager em() {
        if (emf == null) {
            Map<String, String> props = new HashMap<>();
            props.put("jakarta.persistence.jdbc.user", config("DB_USER", "root"));
            props.put("jakarta.persistence.jdbc.password", config("DB_PASSWORD", ""));
            emf = Persistence.createEntityManagerFactory("meddispoPU", props);
        }
        return emf.createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
    }
}