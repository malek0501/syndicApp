package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "resolution")
@Getter
@Setter
public class Resolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resolution")
    private Long idResolution;

    @Column(name = "titre", nullable = false)
    private String titre;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome")
    private ResolutionOutcome outcome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reunion", nullable = false)
    private Reunion reunion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_document", nullable = true)
    private Document minutes;

    @Column(name = "vote_deadline")
    private LocalDateTime voteDeadline; // New field for voting deadline

    public Resolution() {
    }

    public Resolution(String titre, String description, Reunion reunion) {
        this.titre = titre;
        this.description = description;
        this.reunion = reunion;
    }

    // Additional constructor with voteDeadline (optional)
    public Resolution(String titre, String description, Reunion reunion, LocalDateTime voteDeadline) {
        this.titre = titre;
        this.description = description;
        this.reunion = reunion;
        this.voteDeadline = voteDeadline;
    }
}