-- Create the incidents table
CREATE TABLE incidents (
    id_incident BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    etat ENUM('EN_ATTENTE', 'EN_COURS', 'RESOLU') DEFAULT 'EN_ATTENTE',
    date_signalement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    photo_url VARCHAR(500),
    resident_id BIGINT NOT NULL,
    
    -- Foreign key constraint
    CONSTRAINT fk_incident_resident 
        FOREIGN KEY (resident_id) 
        REFERENCES residents(id) 
        ON DELETE CASCADE ON UPDATE CASCADE,
    
    -- Indexes for performance
    INDEX idx_incident_resident (resident_id),
    INDEX idx_incident_etat (etat),
    INDEX idx_incident_date (date_signalement)
);

-- Add some sample incidents for testing
INSERT INTO incidents (titre, description, etat, resident_id) VALUES
('Fuite d\'eau dans la salle de bain', 'Il y a une importante fuite d\'eau au niveau du robinet de la salle de bain. L\'eau s\'accumule sur le sol et risque de causer des dégâts.', 'EN_ATTENTE', 1),
('Panne d\'ascenseur', 'L\'ascenseur principal est en panne depuis ce matin. Il s\'arrête au 2ème étage et refuse de monter plus haut.', 'EN_COURS', 2),
('Problème de chauffage', 'Le chauffage ne fonctionne plus dans l\'appartement depuis 3 jours. La température est très basse.', 'EN_ATTENTE', 3),
('Éclairage défaillant dans le couloir', 'Les ampoules du couloir du 3ème étage sont grillées et n\'ont pas été remplacées.', 'RESOLU', 1),
('Bruit excessif des voisins', 'Les voisins du dessus font beaucoup de bruit tard le soir, ce qui perturbe le sommeil.', 'EN_COURS', 4),
('Problème de serrure', 'La serrure de la porte d\'entrée de l\'immeuble est difficile à tourner et se bloque parfois.', 'EN_ATTENTE', 2);

-- Create a view for incident statistics by residence
CREATE VIEW incident_stats_by_residence AS
SELECT 
    r.nom as residence_nom,
    COUNT(*) as total_incidents,
    SUM(CASE WHEN i.etat = 'EN_ATTENTE' THEN 1 ELSE 0 END) as incidents_en_attente,
    SUM(CASE WHEN i.etat = 'EN_COURS' THEN 1 ELSE 0 END) as incidents_en_cours,
    SUM(CASE WHEN i.etat = 'RESOLU' THEN 1 ELSE 0 END) as incidents_resolus
FROM incidents i
JOIN residents res ON i.resident_id = res.id
JOIN residences r ON res.residence_id = r.id
GROUP BY r.id, r.nom;

-- Create a view for detailed incident information
CREATE VIEW incident_details AS
SELECT 
    i.id_incident,
    i.titre,
    i.description,
    i.etat,
    i.date_signalement,
    i.photo_url,
    res.id as resident_id,
    res.nom as resident_nom,
    res.prenom as resident_prenom,
    res.email as resident_email,
    res.appartement as resident_appartement,
    r.id as residence_id,
    r.nom as residence_nom,
    s.id as syndic_id,
    s.nom as syndic_nom,
    s.prenom as syndic_prenom
FROM incidents i
JOIN residents res ON i.resident_id = res.id
JOIN residences r ON res.residence_id = r.id
LEFT JOIN syndics s ON r.syndic_id = s.id;

-- Add indexes for better performance on the views
CREATE INDEX idx_resident_residence ON residents(residence_id);
CREATE INDEX idx_residence_syndic ON residences(syndic_id);

-- Show table structure
DESCRIBE incidents;

-- Show sample data
SELECT 
    id_incident,
    titre,
    etat,
    date_signalement,
    resident_id
FROM incidents
ORDER BY date_signalement DESC
LIMIT 10;