package com.blackwindow.syndic.services;

import com.blackwindow.syndic.entities.Admin;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.repositories.AdminRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private SyndicRepository syndicRepository;

    @Autowired
    private ResidentRepository residentRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        logger.info("Attempting to load user with raw email: '{}'", email != null ? email : "null");
        if (email == null || email.trim().isEmpty()) {
            logger.error("Empty or null email provided to loadUserByUsername");
            throw new UsernameNotFoundException("Empty or null email provided");
        }

        Syndic syndic = syndicRepository.findByEmail(email).orElse(null);
        if (syndic != null) {
            logger.info("Syndic found: email={}, password=[PROTECTED]", syndic.getEmail());
            return new User(syndic.getEmail(), syndic.getMotDePasse(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_SYNDIC")));
        }

        Resident resident = residentRepository.findByEmail(email).orElse(null);
        if (resident != null) {
            logger.info("Resident found: email={}, password=[PROTECTED]", resident.getEmail());
            return new User(resident.getEmail(), resident.getMotDePasse(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_RESIDENT")));
        }

        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable avec email: " + email));
        logger.info("Admin found: email={}, password=[PROTECTED]", admin.getEmail());
        return new User(admin.getEmail(), admin.getMotDePasse(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }
}