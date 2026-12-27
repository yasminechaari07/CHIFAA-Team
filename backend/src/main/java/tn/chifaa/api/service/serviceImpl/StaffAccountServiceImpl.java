package tn.chifaa.api.service.serviceImpl;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.security.StaffRole;
import tn.chifaa.api.security.TokenFactory;
import tn.chifaa.api.service.StaffAccountService;
import tn.chifaa.api.service.dto.StaffLoginResponseDTO;

@Service
public class StaffAccountServiceImpl implements StaffAccountService {

    private static final int MAX_FAILURES = 5;
    private static final Duration BLOCK_TIME = Duration.ofMinutes(5);

    private record Failures(int count, Instant until) {}

    /** Essais ratés récents, par identifiant (en mémoire seulement). */
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenFactory tokenFactory;
    /** Comparée quand l'identifiant n'existe pas : la réponse prend le même temps. */
    private final String unknownLoginHash;

    public StaffAccountServiceImpl(StaffRepository staffRepository, PasswordEncoder passwordEncoder,
                                   TokenFactory tokenFactory) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenFactory = tokenFactory;
        this.unknownLoginHash = passwordEncoder.encode("aucun compte");
    }

    @Override
    public StaffLoginResponseDTO login(String login, String password) {
        String key = login.trim().toLowerCase(Locale.ROOT);
        failures.values().removeIf(failure -> Instant.now().isAfter(failure.until()));
        Failures previous = failures.get(key);
        if (previous != null && previous.count() >= MAX_FAILURES) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Trop d'essais : attendez 5 minutes");
        }

        Staff staff = staffRepository.findByLogin(key).orElse(null);
        boolean rightPassword = passwordEncoder.matches(password,
                staff == null ? unknownLoginHash : staff.getPasswordHash());
        if (staff == null || !rightPassword || !staff.getActive()) {
            failures.merge(key, new Failures(1, Instant.now().plus(BLOCK_TIME)),
                    (old, first) -> new Failures(old.count() + 1, first.until()));
            // Même message dans tous les cas : on ne révèle pas quels identifiants existent.
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects");
        }
        failures.remove(key);

        StaffRole role = StaffRole.fromDb(staff.getRole())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Aucun espace pour ce rôle"));
        return new StaffLoginResponseDTO(tokenFactory.forStaff(staff.getStaffId()), staff.getStaffId(), role.dbCode());
    }
}
