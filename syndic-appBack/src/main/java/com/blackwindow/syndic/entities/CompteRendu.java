package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "compte_rendu")
@Getter
@Setter
public class CompteRendu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCompteRendu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reunion", nullable = false)
    private Reunion reunion;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "decisions", columnDefinition = "TEXT")
    private String decisions;

    @Column(name = "date_created", nullable = false)
    private LocalDateTime dateCreated;

    @Column(name = "signed", nullable = false)
    private boolean signed = false;

    public CompteRendu() {
        this.dateCreated = LocalDateTime.now();
    }

    public CompteRendu(Reunion reunion, String content, String decisions) {
        this.reunion = reunion;
        this.content = content;
        this.decisions = decisions;
        this.dateCreated = LocalDateTime.now();
        this.signed = false;
    }
}