package com.blackwindow.syndic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ResidenceRequestDTO {

    @NotBlank(message = "Name is required")
    private String nom;

    @NotBlank(message = "Address is required")
    private String adresse;

    @NotBlank(message = "City is required")
    private String ville;

    @Min(value = 0, message = "Number of apartments must be non-negative")
    private Integer nbAppartements;

    // ID du Syndic (relation via id_syndic)
    private Long idSyndic;
}