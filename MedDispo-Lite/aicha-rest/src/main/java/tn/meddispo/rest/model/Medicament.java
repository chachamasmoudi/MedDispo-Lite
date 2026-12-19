package tn.meddispo.rest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "medicament")
public class Medicament {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name = "code_amm")
    public String codeAMM;
    public String nom;
    public int dosage;
    public String forme;
}