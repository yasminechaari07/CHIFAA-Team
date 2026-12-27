package tn.chifaa.api.service.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.security.StaffRole;
import tn.chifaa.api.service.StaffAdminService;
import tn.chifaa.api.service.dto.NewStaffDTO;
import tn.chifaa.api.service.dto.StaffMemberDTO;
import tn.chifaa.api.service.dto.StaffUpdateDTO;

@Service
@Transactional
public class StaffAdminServiceImpl implements StaffAdminService {

    private static final int MIN_PASSWORD_LENGTH = 10;
    /** Limite de BCrypt, en octets. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffAdminServiceImpl(StaffRepository staffRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffMemberDTO> findAll() {
        return staffRepository.findAll(Sort.by("staffId")).stream().map(StaffAdminServiceImpl::toDto).toList();
    }

    @Override
    public StaffMemberDTO create(NewStaffDTO account) {
        StaffRole role = getRole(account.role());
        String passwordHash = hash(account.password());
        String staffId = nextId(role);

        Staff staff = new Staff();
        staff.setStaffId(staffId);
        staff.setLogin(freeLogin(account.login(), staffId));
        staff.setPasswordHash(passwordHash);
        staff.setRole(role.dbCode());
        // La double authentification n'est pas encore développée.
        staff.setMfaEnabled(false);
        staff.setCreatedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        return toDto(staffRepository.save(staff));
    }

    @Override
    public StaffMemberDTO update(String adminId, String staffId, StaffUpdateDTO update) {
        Staff staff = getStaff(staffId);
        StaffRole role = getRole(update.role());
        // Sinon, il pourrait ne plus rester d'admin.
        if (adminId.equals(staffId) && role != StaffRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous ne pouvez pas changer votre rôle");
        }
        String login = freeLogin(update.login(), staffId);
        if (update.password() != null && !update.password().isBlank()) {
            staff.setPasswordHash(hash(update.password()));
        }
        staff.setLogin(login);
        staff.setRole(role.dbCode());
        return toDto(staff);
    }

    @Override
    public StaffMemberDTO deactivate(String adminId, String staffId) {
        if (adminId.equals(staffId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous ne pouvez pas désactiver votre compte");
        }
        return setActive(staffId, false);
    }

    @Override
    public StaffMemberDTO reactivate(String staffId) {
        return setActive(staffId, true);
    }

    private StaffMemberDTO setActive(String staffId, boolean active) {
        Staff staff = getStaff(staffId);
        staff.setActive(active);
        return toDto(staff);
    }

    private Staff getStaff(String staffId) {
        return staffRepository.findById(staffId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
    }

    private static StaffRole getRole(String role) {
        return StaffRole.fromDb(role)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rôle inconnu"));
    }

    /** Vérifie la longueur du mot de passe et renvoie son empreinte. */
    private String hash(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe trop court ou trop long");
        }
        return passwordEncoder.encode(password);
    }

    /** Identifiant en minuscules, comme à la connexion ; 409 si un autre compte l'utilise déjà. */
    private String freeLogin(String wanted, String staffId) {
        String login = wanted.toLowerCase(Locale.ROOT);
        if (staffRepository.findByLogin(login).filter(other -> !other.getStaffId().equals(staffId)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet identifiant est déjà utilisé");
        }
        return login;
    }

    /** Premier code libre du rôle, de 'CT-01' à 'CT-99' (format de schema.sql). */
    private String nextId(StaffRole role) {
        return IntStream.rangeClosed(1, 99).mapToObj(number -> String.format("%s-%02d", role.idPrefix(), number))
                .filter(id -> !staffRepository.existsById(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INSUFFICIENT_STORAGE,
                        "Plus aucun code libre pour ce rôle"));
    }

    private static StaffMemberDTO toDto(Staff staff) {
        return new StaffMemberDTO(staff.getStaffId(), staff.getLogin(), staff.getRole(), staff.getActive(),
                staff.getCreatedAt());
    }
}
