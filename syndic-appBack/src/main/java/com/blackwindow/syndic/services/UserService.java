package com.blackwindow.syndic.services;

import com.blackwindow.syndic.entities.Admin;
import com.blackwindow.syndic.entities.Resident;
import com.blackwindow.syndic.entities.Syndic;
import com.blackwindow.syndic.repositories.AdminRepository;
import com.blackwindow.syndic.repositories.ResidentRepository;
import com.blackwindow.syndic.repositories.ResidenceRepository;
import com.blackwindow.syndic.repositories.SyndicRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final ResidentRepository residentRepository;
    private final SyndicRepository syndicRepository;
    private final AdminRepository adminRepository;
    private final ResidenceRepository residenceRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(ResidentRepository residentRepository, SyndicRepository syndicRepository, AdminRepository adminRepository,
                       ResidenceRepository residenceRepository, PasswordEncoder passwordEncoder) {
        this.residentRepository = residentRepository;
        this.syndicRepository = syndicRepository;
        this.adminRepository = adminRepository;
        this.residenceRepository = residenceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Resident registerResident(Resident resident) {
        // La résidence est déjà définie dans ResidentMapper, pas besoin de vérifier residenceId
        resident.setApproved(false);
        return residentRepository.save(resident);
    }

    public Syndic registerSyndic(Syndic syndic) {
        return syndicRepository.save(syndic);
    }

    public void registerAdmin(Admin admin) {
        adminRepository.save(admin);
    }

    public Resident approveResident(Long residentId, Syndic syndic) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found"));
        if (resident.getResidence() == null || !resident.getResidence().getSyndic().equals(syndic)) {
            throw new RuntimeException("Syndic does not manage this residence");
        }
        resident.setApproved(true);
        return residentRepository.save(resident);
    }
}