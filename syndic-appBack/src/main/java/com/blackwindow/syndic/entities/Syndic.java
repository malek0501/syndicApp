package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "syndic")
@Getter
@Setter
public class Syndic extends Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Telephone is required")
    @Column(nullable = false)
    private String telephone;

    public Syndic() {}
    public Syndic(String nom, String prenom, String email, String motDePasse, String telephone) {
        super(nom, prenom, email, motDePasse);
        this.telephone = telephone;
    }
}