package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "incident")
@Getter
@Setter
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incident")
    private Long idIncident;

    @Column(name = "titre", nullable = false)
    private String titre;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat", nullable = false)
    private EtatIncident etat;

    @Column(name = "date_signalement", nullable = false)
    private LocalDateTime dateSignalement;

    @Column(name = "photo_url")
    private String photoUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_resident", nullable = false)
    private Resident resident;

    public Incident() {
        this.dateSignalement = LocalDateTime.now();
        this.etat = EtatIncident.EN_ATTENTE;
    }

    public Incident(String titre, String description, Resident resident) {
        this();
        this.titre = titre;
        this.description = description;
        this.resident = resident;
    }

    @PrePersist
    protected void onCreate() {
        if (dateSignalement == null) {
            dateSignalement = LocalDateTime.now();
        }
        if (etat == null) {
            etat = EtatIncident.EN_ATTENTE;
        }
    }
}
