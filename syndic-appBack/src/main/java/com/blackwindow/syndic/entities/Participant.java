// src/main/java/com/blackwindow/syndic/entities/Participant.java
package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "participant")
@Getter
@Setter
public class Participant {
    @EmbeddedId
    private ParticipantId id;

    @ManyToOne
    @JoinColumn(name = "idResident", insertable = false, updatable = false)
    private Resident resident;

    @ManyToOne
    @JoinColumn(name = "idReunion", insertable = false, updatable = false)
    private Reunion reunion;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ParticipationStatus status;

    public Participant() {
    }

    public Participant(ParticipantId id, ParticipationStatus status) {
        this.id = id;
        this.status = status;
    }
}