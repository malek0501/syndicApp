package com.blackwindow.syndic.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "resident")
@Getter
@Setter
public class Resident extends Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Apartment is required")
    @Column(name = "appartement", nullable = false)
    private String appartement;

    @NotBlank(message = "Telephone is required")
    @Column(name = "telephone", nullable = false)
    private String telephone;

    @ManyToOne
    @JoinColumn(name = "id_residence")
    @JsonBackReference
    private Residence residence;

    @Column(name = "approved")
    private boolean approved = false;

    // Transient field to capture residenceId from frontend
    @Transient
    private Long residenceId;

    public Resident() {
        // Default constructor for JPA
    }

    public Resident(String nom, String prenom, String email, String motDePasse, String appartement, String telephone, Residence residence) {
        super(nom, prenom, email, motDePasse);
        this.appartement = appartement;
        this.telephone = telephone;
        this.residence = residence;
    }
}