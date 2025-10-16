package com.blackwindow.syndic.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CompteRenduResponseDTO {
    private Long idCompteRendu;
    private String content;
    private String decisions;
    private LocalDateTime dateCreated;
    private boolean signed;
}