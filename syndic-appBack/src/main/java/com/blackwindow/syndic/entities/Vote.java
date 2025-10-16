package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "vote")
@IdClass(VoteId.class)
@Getter
@Setter
public class Vote {

    @Id
    @Column(name = "id_resident")
    private Long idResident;

    @Id
    @Column(name = "id_resolution")
    private Long idResolution;

    @Column(name = "choix", nullable = false)
    @Enumerated(EnumType.STRING)
    private Choix choix;

    @Column(name = "date_vote", nullable = false)
    private LocalDate dateVote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_resident", insertable = false, updatable = false)
    private Resident resident;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_resolution", insertable = false, updatable = false)
    private Resolution resolution;

    public Vote() {
    }

    public Vote(Long idResident, Long idResolution, Choix choix, LocalDate dateVote) {
        this.idResident = idResident;
        this.idResolution = idResolution;
        this.choix = choix;
        this.dateVote = dateVote;
    }

    // Add this method to return the composite key
    public VoteId getId() {
        return new VoteId(idResident, idResolution);
    }
}