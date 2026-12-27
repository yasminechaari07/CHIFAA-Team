package tn.chifaa.api.config;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.security.StaffRole;

/**
 * Crée au démarrage un compte de démonstration par rôle, s'il n'existe pas encore.
 *
 * <p>Leur mot de passe commun vient de CHIFAA_DEMO_STAFF_PASSWORD (backend/.env) : il n'est
 * jamais dans Git, et la base n'en garde que l'empreinte. Sans cette variable, aucun compte
 * n'est créé. À RETIRER avant toute vraie utilisation.</p>
 */
@Component
public class DemoStaffAccounts implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoStaffAccounts.class);
    private static final int MIN_LENGTH = 10;

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public DemoStaffAccounts(StaffRepository staffRepository, PasswordEncoder passwordEncoder,
                             @Value("${chifaa.staff.demo-password:}") String password) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
        this.password = password.trim();
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password.length() < MIN_LENGTH) {
            log.warn("Comptes de démonstration du personnel non créés : CHIFAA_DEMO_STAFF_PASSWORD "
                    + "est absent ou fait moins de {} caractères.", MIN_LENGTH);
            return;
        }
        add("AD-01", "admin@chifaa.test", StaffRole.ADMIN);
        add("DS-01", "donnees@chifaa.test", StaffRole.DATA_STEWARD);
        add("CR-01", "clinique@chifaa.test", StaffRole.CLINICAL_REVIEWER);
        add("SR-01", "securite@chifaa.test", StaffRole.SAFETY_REVIEWER);
        add("SR-02", "securite2@chifaa.test", StaffRole.SAFETY_REVIEWER);
        add("CT-01", "contenu@chifaa.test", StaffRole.CONTENT_TEAM);
    }

    private void add(String staffId, String login, StaffRole role) {
        if (staffRepository.existsById(staffId) || staffRepository.findByLogin(login).isPresent()) {
            return;
        }
        Staff staff = new Staff();
        staff.setStaffId(staffId);
        staff.setLogin(login);
        staff.setPasswordHash(passwordEncoder.encode(password));
        staff.setRole(role.dbCode());
        // La double authentification n'est pas encore développée.
        staff.setMfaEnabled(false);
        staff.setCreatedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        staffRepository.save(staff);
        log.info("Compte de démonstration créé : {} ({})", login, role.dbCode());
    }
}
