package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "reunion")
@Getter
@Setter
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reunion")
    private Long idReunion;

    @Column(name = "titre")
    private String titre;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "ordre_du_jour")
    private String ordreDuJour;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReunionStatus status = ReunionStatus.PLANNED;

    @Column(name = "allow_resident_agenda")
    private boolean allowResidentAgenda = false;

    @Column(name = "minutes")
    private String minutes;

    @Column(name = "location")
    @Enumerated(EnumType.STRING)
    private LocationType location = LocationType.PRESENTIAL;

    @ManyToOne
    @JoinColumn(name = "id_residence")
    private Residence residence;

    @OneToMany(mappedBy = "reunion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Participant> participants = new HashSet<>();

    @OneToMany(mappedBy = "reunion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AgendaItem> agendaItems = new HashSet<>();

    @OneToMany(mappedBy = "reunion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Resolution> resolutions = new HashSet<>();

    @OneToMany(mappedBy = "reunion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Document> documents = new HashSet<>();

    public Reunion() {
        // Default constructor for JPA
    }

    public Reunion(String titre, LocalDate date, String ordreDuJour, Residence residence) {
        this.titre = titre;
        this.date = date;
        this.ordreDuJour = ordreDuJour;
        this.residence = residence;
    }

    public void setDocuments(Set<Document> documents) {
        this.documents.clear();
        if (documents != null) {
            this.documents.addAll(documents);
        }
    }

    public void setParticipants(Set<Participant> participants) {
        this.participants.clear();
        if (participants != null) {
            this.participants.addAll(participants);
        }
    }

    public void setAgendaItems(Set<AgendaItem> agendaItems) {
        this.agendaItems.clear();
        if (agendaItems != null) {
            this.agendaItems.addAll(agendaItems);
        }
    }

    public void setResolutions(Set<Resolution> resolutions) {
        this.resolutions.clear();
        if (resolutions != null) {
            this.resolutions.addAll(resolutions);
        }
    }
}