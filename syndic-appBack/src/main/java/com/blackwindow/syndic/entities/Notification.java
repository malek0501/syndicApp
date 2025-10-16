package com.blackwindow.syndic.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Setter;


import java.time.LocalDateTime;

@Entity

@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNotification;
    private String message;
    private LocalDateTime dateSent;
    @Setter
    private boolean isRead;

    @ManyToOne
    @JoinColumn(name = "id_reunion")
    private Reunion reunion;

    @ManyToOne
    @JoinColumn(name = "id_resident")
    private Resident recipient;

    public Notification() {
        // Default constructor for JPA
    }

    public Notification(String message, LocalDateTime dateSent, boolean isRead, Reunion reunion, Resident recipient) {
        this.message = message;
        this.dateSent = dateSent;
        this.isRead = isRead;
        this.reunion = reunion;
        this.recipient = recipient;
    }

}