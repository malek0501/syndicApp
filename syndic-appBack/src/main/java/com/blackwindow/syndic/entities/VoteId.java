package com.blackwindow.syndic.entities;

import lombok.Data;

import java.io.Serializable;

@Data
public class VoteId implements Serializable {
    private Long idResident;
    private Long idResolution;

    public VoteId() {
    }

    public VoteId(Long idResident, Long idResolution) {
        this.idResident = idResident;
        this.idResolution = idResolution;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VoteId voteId = (VoteId) o;
        return idResident.equals(voteId.idResident) && idResolution.equals(voteId.idResolution);
    }

    @Override
    public int hashCode() {
        return 31 * idResident.hashCode() + idResolution.hashCode();
    }
}