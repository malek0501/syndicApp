package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocument;

    @Column(nullable = false)
    private String nomFichier; // Derived from uploaded file name

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeDocument type;

    @Column(nullable = false)
    private String url; // Path or URL to the stored file

    @Column(nullable = false, columnDefinition = "DATE DEFAULT CURRENT_DATE")
    private LocalDate dateAjout;

    @ManyToOne
    @JoinColumn(name = "created_by", referencedColumnName = "id")
    private Syndic createdBy;

    @ManyToOne
    @JoinColumn(name = "id_reunion")
    private Reunion reunion;

    public Document() {
        // Default constructor for JPA
    }

    public Document(String nomFichier, TypeDocument type, String url, LocalDate dateAjout, Syndic createdBy, Reunion reunion) {
        this.nomFichier = nomFichier;
        this.type = type;
        this.url = url;
        this.dateAjout = dateAjout;
        this.createdBy = createdBy;
        this.reunion = reunion;
    }
}