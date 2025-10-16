package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AgendaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgendaItem;
    private String description;
    private boolean proposedByResident;

    @ManyToOne
    @JoinColumn(name = "id_reunion")
    private Reunion reunion;

    @ManyToOne
    @JoinColumn(name = "id_resident")
    private Resident resident; // Who proposed it

    public AgendaItem() {
        // Default constructor for JPA
    }

    public AgendaItem(String description, boolean proposedByResident, Reunion reunion, Resident resident) {
        this.description = description;
        this.proposedByResident = proposedByResident;
        this.reunion = reunion;
        this.resident = resident;
    }
}