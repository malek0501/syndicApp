// src/main/java/com/blackwindow/syndic/repositories/AdminRepository.java
package com.blackwindow.syndic.repositories;

import com.blackwindow.syndic.entities.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, String> {
    Optional<Admin> findByEmail(String email);
}