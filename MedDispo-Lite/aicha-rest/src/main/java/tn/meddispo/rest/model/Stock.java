package tn.meddispo.rest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "stock")
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "pharmacie_id")
    public Pharmacie pharmacie;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "medicament_id")
    public Medicament medicament;
    public int quantite;
}