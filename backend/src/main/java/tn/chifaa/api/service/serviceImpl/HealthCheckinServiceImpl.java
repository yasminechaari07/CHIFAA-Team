package tn.chifaa.api.service.serviceImpl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.HealthCheckin;
import tn.chifaa.api.repository.HealthCheckinRepository;
import tn.chifaa.api.service.HealthCheckinService;
import tn.chifaa.api.service.HealthConsentService;
import tn.chifaa.api.service.dto.HealthCheckinDTO;

@Service
@Transactional
public class HealthCheckinServiceImpl implements HealthCheckinService {

    /** Le jour choisi est celui de l'utilisatrice : à minuit passé, il est en avance sur l'UTC. */
    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");

    private final HealthCheckinRepository healthCheckinRepository;
    private final HealthConsentService healthConsentService;

    public HealthCheckinServiceImpl(HealthCheckinRepository healthCheckinRepository,
                                    HealthConsentService healthConsentService) {
        this.healthCheckinRepository = healthCheckinRepository;
        this.healthConsentService = healthConsentService;
    }

    @Override
    public HealthCheckinDTO create(String userPid, HealthCheckinDTO dto) {
        Consent consent = healthConsentService.requireGiven(userPid);
        if (dto.checkinDate().isAfter(LocalDate.now(TUNIS))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date de bilan dans le futur");
        }
        HealthCheckin checkin = new HealthCheckin();
        checkin.setCheckinId(UUID.randomUUID().toString());
        checkin.setUser(consent.getUser());
        checkin.setCheckinDate(dto.checkinDate().toString());
        checkin.getSideEffects().addAll(dto.sideEffects());
        return toDto(healthCheckinRepository.save(checkin));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthCheckinDTO> findHistory(String userPid) {
        healthConsentService.requireGiven(userPid);
        return healthCheckinRepository.findHistory(userPid).stream()
                .map(HealthCheckinServiceImpl::toDto).toList();
    }

    private static HealthCheckinDTO toDto(HealthCheckin checkin) {
        return new HealthCheckinDTO(checkin.getCheckinId(), LocalDate.parse(checkin.getCheckinDate()),
                Set.copyOf(checkin.getSideEffects()));
    }
}
