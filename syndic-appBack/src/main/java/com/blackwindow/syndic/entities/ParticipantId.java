// src/main/java/com/blackwindow/syndic/entities/ParticipantId.java
package com.blackwindow.syndic.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class ParticipantId implements Serializable {
    private Long idResident;
    private Long idReunion;

    // Default constructor
    public ParticipantId() {}

    // Parameterized constructor
    public ParticipantId(Long idResident, Long idReunion) {
        this.idResident = idResident;
        this.idReunion = idReunion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParticipantId that = (ParticipantId) o;
        return idResident.equals(that.idResident) && idReunion.equals(that.idReunion);
    }

    @Override
    public int hashCode() {
        return 31 * idResident.hashCode() + idReunion.hashCode();
    }
}