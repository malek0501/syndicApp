package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResolutionRequestDTO {
    private String titre;
    private String description;
    private LocalDateTime voteDeadline; // New field
}