package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Paiement {

    @Id
    private Integer idPaiement;
    private BigDecimal montantPaye;
    private LocalDate datePaiement;

    @ManyToOne
    @JoinColumn(name = "id_resident")
    private Resident resident;

    @ManyToOne
    @JoinColumn(name = "id_charge")
    private Charge charge;

    public Paiement() {
        // Default constructor for JPA
    }

    public Paiement(Integer idPaiement, BigDecimal montantPaye, LocalDate datePaiement) {
        this.idPaiement = idPaiement;
        this.montantPaye = montantPaye;
        this.datePaiement = datePaiement;
    }
}
