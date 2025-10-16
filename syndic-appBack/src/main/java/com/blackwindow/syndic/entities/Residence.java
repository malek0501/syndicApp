package com.blackwindow.syndic.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "residence")
@Getter
@Setter
public class Residence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idResidence;

    @NotBlank(message = "Name is required")
    private String nom;

    @NotBlank(message = "Address is required")
    private String adresse;

    @NotBlank(message = "City is required")
    private String ville;

    private Integer nbAppartements;

    @ManyToOne
    @JoinColumn(name = "id_syndic")
    @JsonBackReference
    private Syndic syndic;

    public Residence() {
        // Default constructor for JPA
    }

    public Residence(Long idResidence, String nom, String adresse, String ville, Integer nbAppartements, Syndic syndic) {
        this.idResidence = idResidence;
        this.nom = nom;
        this.adresse = adresse;
        this.ville = ville;
        this.nbAppartements = nbAppartements;
        this.syndic = syndic;
    }
}