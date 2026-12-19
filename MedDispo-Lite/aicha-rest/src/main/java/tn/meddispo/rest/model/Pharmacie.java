package tn.meddispo.rest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pharmacie")
public class Pharmacie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nom;
    public String ville;
    public String telephone;
    @Column(name = "de_garde")
    public boolean deGarde;
}