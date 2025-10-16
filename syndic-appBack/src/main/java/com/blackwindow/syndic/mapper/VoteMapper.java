package com.blackwindow.syndic.mapper;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.blackwindow.syndic.dto.VoteRequestDTO;
import com.blackwindow.syndic.dto.VoteResponseDTO;
import com.blackwindow.syndic.entities.Vote;

@Component
public class VoteMapper {

    public Vote toEntity(VoteRequestDTO dto) {
        Vote vote = new Vote();
        vote.setIdResident(dto.getIdResident()); // Set individual fields
        vote.setIdResolution(dto.getIdResolution()); // Set individual fields
        vote.setChoix(dto.getChoix());
        vote.setDateVote(LocalDate.now()); // Set current date as default
        return vote;
    }

    public VoteResponseDTO toDto(Vote vote) {
        VoteResponseDTO dto = new VoteResponseDTO();
        dto.setIdResident(vote.getIdResident());
        dto.setIdResolution(vote.getIdResolution());
        dto.setChoix(vote.getChoix() != null ? vote.getChoix().toString() : "");
        dto.setDateVote(vote.getDateVote() != null ? vote.getDateVote().toString() : "");
        dto.setDescription(vote.getResolution() != null ? vote.getResolution().getDescription() : "");
        return dto;
    }
}