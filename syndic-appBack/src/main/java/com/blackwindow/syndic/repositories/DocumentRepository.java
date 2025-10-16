// src/main/java/com/blackwindow/syndic/repositories/DocumentRepository.java
package com.blackwindow.syndic.repositories;

import com.blackwindow.syndic.entities.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    // Custom query methods can be added here if needed
}