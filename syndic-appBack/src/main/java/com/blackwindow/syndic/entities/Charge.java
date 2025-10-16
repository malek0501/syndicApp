package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Getter
@Setter
public class Charge {

    @Id
    private Integer idCharge;
    private String description;
    private BigDecimal montant;
    private LocalDate mois;

    @ManyToOne
    @JoinColumn(name = "id_residence")
    private Residence residence;

    public Charge() {
        // Default constructor for JPA
    }

    public Charge(Integer idCharge, String description, BigDecimal montant, LocalDate mois, Residence residence) {
        this.idCharge = idCharge;
        this.description = description;
        this.montant = montant;
        this.mois = mois;
        this.residence = residence;
    }
}