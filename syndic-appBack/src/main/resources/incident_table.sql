-- Create the incident table
CREATE TABLE IF NOT EXISTS incident (
    id_incident BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description TEXT(1000) NOT NULL,
    etat ENUM('EN_ATTENTE', 'EN_COURS', 'RESOLU') NOT NULL DEFAULT 'EN_ATTENTE',
    date_signalement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    photo_url VARCHAR(500),
    id_resident BIGINT NOT NULL,
    
    CONSTRAINT fk_incident_resident 
        FOREIGN KEY (id_resident) 
        REFERENCES resident(id) 
        ON DELETE CASCADE ON UPDATE CASCADE,
        
    INDEX idx_incident_resident (id_resident),
    INDEX idx_incident_etat (etat),
    INDEX idx_incident_date (date_signalement)
);

-- Insert some sample data
INSERT INTO incident (titre, description, etat, date_signalement, id_resident) VALUES
('Fuite d eau dans la cuisine', 'Il y a une fuite d eau sous l évier de la cuisine depuis ce matin. L eau coule continuellement.', 'EN_ATTENTE', '2024-03-15 09:30:00', 1),
('Problème de chauffage', 'Le chauffage ne fonctionne plus dans le salon. La température a chuté considérablement.', 'EN_COURS', '2024-03-14 18:45:00', 2),
('Panne d ascenseur', 'L ascenseur est bloqué entre le 2ème et 3ème étage. Les boutons ne répondent plus.', 'EN_ATTENTE', '2024-03-16 11:20:00', 3),
('Nuisance sonore', 'Bruit excessif provenant de l appartement du dessus tous les soirs après 22h.', 'RESOLU', '2024-03-10 22:15:00', 4),
('Éclairage défaillant', 'L éclairage dans le couloir du 4ème étage ne fonctionne plus depuis plusieurs jours.', 'EN_COURS', '2024-03-13 16:30:00', 1);