package com.blackwindow.syndic.controllers;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blackwindow.syndic.dto.AdminRequestDTO;
import com.blackwindow.syndic.dto.AuthRequest;
import com.blackwindow.syndic.dto.ResidentRequestDTO;
import com.blackwindow.syndic.dto.SyndicRequestDTO;
import com.blackwindow.syndic.entities.Admin;
import com.blackwindow.syndic.entities.Residence;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.mapper.AdminMapper;
import com.blackwindow.syndic.mapper.ResidentMapper;
import com.blackwindow.syndic.mapper.SyndicMapper;
import com.blackwindow.syndic.repositories.AdminRepository;
import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import com.blackwindow.syndic.security.JwtUtil;
import com.blackwindow.syndic.services.ResidentService;
import com.blackwindow.syndic.services.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final ResidentService residentService;
    private final ResidentRepository residentRepository;
    private final SyndicRepository syndicRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResidenceRepository residenceRepository;
    private final AdminRepository adminRepository;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
                          UserService userService,
                          ResidentService residentService, ResidentRepository residentRepository, SyndicRepository syndicRepository,
                          PasswordEncoder passwordEncoder, ResidenceRepository residenceRepository, AdminRepository adminRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.residentService = residentService;
        this.residentRepository = residentRepository;
        this.syndicRepository = syndicRepository;
        this.passwordEncoder = passwordEncoder;
        this.residenceRepository = residenceRepository;
        this.adminRepository = adminRepository;
    }

    // Existing register endpoints...
    @PostMapping("/register/resident")
    public ResponseEntity<Map<String, Object>> registerResident(@Valid @RequestBody ResidentRequestDTO residentDTO) {
        logger.info("📩 Tentative d'inscription d'un résident : {}", residentDTO.getEmail());

        if (residentRepository.findByEmail(residentDTO.getEmail()).isPresent()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Email déjà utilisé");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        Residence residence = null;
        if (residentDTO.getResidenceName() != null && !residentDTO.getResidenceName().isEmpty()) {
            residence = residenceRepository.findByNom(residentDTO.getResidenceName())
                    .orElseThrow(() -> new RuntimeException("Résidence introuvable avec nom: " + residentDTO.getResidenceName()));
        }

        String encodedPassword = passwordEncoder.encode(residentDTO.getMotDePasse());
        logger.info("Mot de passe haché pour {}: {}", residentDTO.getEmail(), encodedPassword);
        residentDTO.setMotDePasse(encodedPassword);
        Resident resident = ResidentMapper.toEntity(residentDTO, residence);
        userService.registerResident(resident);

        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("status", "success");
        successResponse.put("message", "Registration succeeded");
        return ResponseEntity.ok(successResponse);
    }

    @PostMapping("/register/syndic")
    public ResponseEntity<?> registerSyndic(@RequestBody SyndicRequestDTO syndicDTO) {
        logger.info("📩 Tentative d'inscription d'un syndic : {}", syndicDTO.getEmail());

        if (syndicRepository.findByEmail(syndicDTO.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email déjà utilisé"));
        }

        String encodedPassword = passwordEncoder.encode(syndicDTO.getMotDePasse());
        syndicDTO.setMotDePasse(encodedPassword);
        Syndic syndic = SyndicMapper.toEntity(syndicDTO);
        userService.registerSyndic(syndic);

        return ResponseEntity.ok(Map.of("message", "✅ Syndic enregistré avec succès !"));
    }
    @PostMapping("/register/admin")
    public ResponseEntity<?> registerAdmin(@RequestBody AdminRequestDTO adminDTO) {
        logger.info("📩 Tentative d'inscription d'un admin : {}", adminDTO.getEmail());

        if (adminRepository.findByEmail(adminDTO.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email déjà utilisé"));
        }

        String encodedPassword = passwordEncoder.encode(adminDTO.getMotDePasse());
        adminDTO.setMotDePasse(encodedPassword);
        Admin admin = AdminMapper.toEntity(adminDTO); // Password encoded in mapper
        userService.registerAdmin(admin); // Assume UserService has this method

        return ResponseEntity.ok(Map.of("message", "✅ Admin enregistré avec succès !"));
    }

    // Existing login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        String email = authRequest.getEmail();
        String motDePasse = authRequest.getMotDePasse();
        System.out.println("📩 Requête brute reçue : " + authRequest);
        System.out.println("Email reçu : " + email);
        System.out.println("Mot de passe reçu : " + motDePasse);

        logger.info("🔑 Tentative de connexion avec email: {}", authRequest.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getMotDePasse())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            logger.info("✅ Authentification réussie pour {}", userDetails.getUsername());

            return ResponseEntity.ok(Map.of("token", token));

        } catch (Exception e) {
            logger.error("❌ Échec d'authentification : {}", e.getMessage());
            return ResponseEntity.status(401).body(Map.of("message", e.getMessage()));
        }
    }

    // Existing getCurrentUser endpoint...
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('RESIDENT', 'SYNDIC', 'ADMIN')")
    public ResponseEntity<?> getCurrentUser(Principal principal) {
        String email = principal.getName();

        Object dto = residentRepository.findByEmail(email)
                .map(resident -> (Object) ResidentMapper.toDto(resident))
                .or(() -> syndicRepository.findByEmail(email)
                        .map(syndic -> (Object) SyndicMapper.toDto(syndic)))
                .or(() -> adminRepository.findByEmail(email)
                        .map(admin -> (Object) AdminMapper.toDto(admin)))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable avec email: " + email));

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/pending-residents")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<List<Resident>> getPendingResidents(Principal principal) {
        String email = principal.getName();
        Syndic syndic = syndicRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));
        List<Resident> pendingResidents = residentRepository.findUnapprovedResidentsBySyndicId(syndic.getId());
        return ResponseEntity.ok(pendingResidents);
    }

    @PutMapping("/approve-resident/{id}")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> approveResident(@PathVariable Long id, Principal principal) {
        String email = principal.getName();
        // Verify syndic exists
        syndicRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resident not found: " + id));
        resident.setApproved(true);
        residentRepository.save(resident);
        logger.info("✅ Resident approved by syndic {}: {}", email, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete-resident/{id}")
    @PreAuthorize("hasRole('SYNDIC')")
    public ResponseEntity<?> deleteResident(@PathVariable Long id, Principal principal) {
        String email = principal.getName();
        // Verify syndic exists
        syndicRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Syndic not found: " + email));
        
        try {
            // Use the service method for cascade deletion
            residentService.deleteUnapprovedResident(id);
            logger.info("🗑️ Resident deleted by syndic {}: {}", email, id);
            return ResponseEntity.ok(Map.of("message", "Resident deleted successfully"));
        } catch (RuntimeException e) {
            logger.warn("❌ Failed to delete resident by syndic {}: {} - {}", email, id, e.getMessage());
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('RESIDENT', 'SYNDIC', 'ADMIN')") // Updated to include ADMIN
    public ResponseEntity<?> updateCurrentUser(Principal principal, @Valid @RequestBody Map<String, String> updates) {
        String email = principal.getName();
        logger.info("🔄 Tentative de mise à jour du profil pour email: {}", email);

        Syndic syndic = syndicRepository.findByEmail(email).orElse(null);
        Resident resident = residentRepository.findByEmail(email).orElse(null);
        Admin admin = adminRepository.findByEmail(email).orElse(null);

        if (syndic == null && resident == null && admin == null) {
            logger.error("Utilisateur introuvable avec email: {}", email);
            return ResponseEntity.status(404).body(Map.of("error", "Utilisateur non trouvé"));
        }

        String oldPassword = updates.get("oldPassword");
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            logger.error("❌ Ancien mot de passe requis pour la mise à jour");
            return ResponseEntity.status(400).body(Map.of("error", "Old password is required"));
        }

        try {
            if (syndic != null) {
                if (!passwordEncoder.matches(oldPassword, syndic.getMotDePasse())) {
                    logger.error("❌ Ancien mot de passe incorrect pour syndic: {}", email);
                    return ResponseEntity.status(401).body(Map.of("error", "Incorrect old password"));
                }
                updateSyndic(syndic, updates);
                syndicRepository.save(syndic);
                logger.info("✅ Profil Syndic mis à jour avec succès pour email: {}", email);
                return ResponseEntity.ok(SyndicMapper.toDto(syndic));
            } else if (resident != null) {
                if (!passwordEncoder.matches(oldPassword, resident.getMotDePasse())) {
                    logger.error("❌ Ancien mot de passe incorrect pour resident: {}", email);
                    return ResponseEntity.status(401).body(Map.of("error", "Incorrect old password"));
                }
                updateResident(resident, updates);
                residentRepository.save(resident);
                logger.info("✅ Profil Resident mis à jour avec succès pour email: {}", email);
                return ResponseEntity.ok(ResidentMapper.toDto(resident));
            } else if (admin != null) {
                if (!passwordEncoder.matches(oldPassword, admin.getMotDePasse())) {
                    logger.error("❌ Ancien mot de passe incorrect pour admin: {}", email);
                    return ResponseEntity.status(401).body(Map.of("error", "Incorrect old password"));
                }
                updateAdmin(admin, updates);
                adminRepository.save(admin);
                logger.info("✅ Profil Admin mis à jour avec succès pour email: {}", email);
                return ResponseEntity.ok(AdminMapper.toDto(admin));
            }
        } catch (Exception e) {
            logger.error("❌ Erreur lors de la mise à jour du profil: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Échec de la mise à jour: " + e.getMessage()));
        }

        return ResponseEntity.status(500).body(Map.of("error", "Type d'utilisateur inconnu"));
    }

    private void updateAdmin(Admin admin, Map<String, String> updates) {
        updates.forEach((key, value) -> {
            switch (key) {
                case "nom":
                    if (value != null && !value.trim().isEmpty()) admin.setNom(value.trim());
                    break;
                case "prenom":
                    if (value != null && !value.trim().isEmpty()) admin.setPrenom(value.trim());
                    break;
                case "email":
                    if (value != null && !value.trim().isEmpty() && !admin.getEmail().equals(value.trim())) {
                        if (adminRepository.findByEmail(value.trim()).isPresent()) {
                            throw new IllegalArgumentException("Email déjà utilisé");
                        }
                        admin.setEmail(value.trim());
                    }
                    break;
                case "telephone":
                    if (value != null && !value.trim().isEmpty()) admin.setTelephone(value.trim());
                    break;
                case "motDePasse":
                    if (value != null && !value.trim().isEmpty()) {
                        admin.setMotDePasse(passwordEncoder.encode(value.trim()));
                    }
                    break;
                case "oldPassword": // Ignore after verification
                    break;
            }
        });
    }
    private void updateSyndic(Syndic syndic, Map<String, String> updates) {
        updates.forEach((key, value) -> {
            switch (key) {
                case "nom":
                    if (value != null && !value.trim().isEmpty()) syndic.setNom(value.trim());
                    break;
                case "prenom":
                    if (value != null && !value.trim().isEmpty()) syndic.setPrenom(value.trim());
                    break;
                case "email":
                    if (value != null && !value.trim().isEmpty() && !syndic.getEmail().equals(value.trim())) {
                        if (syndicRepository.findByEmail(value.trim()).isPresent()) {
                            throw new IllegalArgumentException("Email déjà utilisé");
                        }
                        syndic.setEmail(value.trim());
                    }
                    break;
                case "telephone":
                    if (value != null && !value.trim().isEmpty()) syndic.setTelephone(value.trim());
                    break;
                case "motDePasse":
                    if (value != null && !value.trim().isEmpty()) {
                        syndic.setMotDePasse(passwordEncoder.encode(value.trim()));
                    }
                    break;
                case "oldPassword": // Ignore old password after verification
                    break;
            }
        });
    }

    private void updateResident(Resident resident, Map<String, String> updates) {
        updates.forEach((key, value) -> {
            switch (key) {
                case "nom":
                    if (value != null && !value.trim().isEmpty()) resident.setNom(value.trim());
                    break;
                case "prenom":
                    if (value != null && !value.trim().isEmpty()) resident.setPrenom(value.trim());
                    break;
                case "email":
                    if (value != null && !value.trim().isEmpty() && !resident.getEmail().equals(value.trim())) {
                        if (residentRepository.findByEmail(value.trim()).isPresent()) {
                            throw new IllegalArgumentException("Email déjà utilisé");
                        }
                        resident.setEmail(value.trim());
                    }
                    break;
                case "telephone":
                    if (value != null && !value.trim().isEmpty()) resident.setTelephone(value.trim());
                    break;
                case "appartement":
                    if (value != null && !value.trim().isEmpty()) resident.setAppartement(value.trim());
                    break;
                case "motDePasse":
                    if (value != null && !value.trim().isEmpty()) {
                        resident.setMotDePasse(passwordEncoder.encode(value.trim()));
                    }
                    break;
                case "oldPassword": // Ignore old password after verification
                    break;
            }
        });
    }
}