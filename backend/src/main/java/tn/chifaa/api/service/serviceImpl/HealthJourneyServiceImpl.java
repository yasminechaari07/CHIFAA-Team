package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.HealthProfile;
import tn.chifaa.api.repository.HealthProfileRepository;
import tn.chifaa.api.service.HealthConsentService;
import tn.chifaa.api.service.HealthJourneyService;
import tn.chifaa.api.service.dto.FertilityDTO;
import tn.chifaa.api.service.dto.HealthJourneyDTO;

@Service
@Transactional
public class HealthJourneyServiceImpl implements HealthJourneyService {

    private final HealthProfileRepository healthProfileRepository;
    private final HealthConsentService healthConsentService;

    public HealthJourneyServiceImpl(HealthProfileRepository healthProfileRepository,
                                    HealthConsentService healthConsentService) {
        this.healthProfileRepository = healthProfileRepository;
        this.healthConsentService = healthConsentService;
    }

    @Override
    @Transactional(readOnly = true)
    public HealthJourneyDTO find(String userPid) {
        healthConsentService.requireGiven(userPid);
        return healthProfileRepository.findById(userPid).map(HealthJourneyServiceImpl::toDto)
                .orElse(new HealthJourneyDTO(null, null, null, null, Set.of(), null));
    }

    @Override
    public HealthJourneyDTO save(String userPid, HealthJourneyDTO journey) {
        Consent consent = healthConsentService.requireGiven(userPid);
        if (journey.diagnosisYear() != null && journey.diagnosisYear() > Year.now().getValue()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Année de diagnostic dans le futur");
        }
        HealthProfile profile = profileToUpdate(userPid, consent);
        profile.setCancerType(journey.cancerType());
        profile.setCarePhase(journey.carePhase());
        profile.setDiagnosisPeriodBand(journey.diagnosisPeriodBand());
        profile.setDiagnosisYear(journey.diagnosisYear());
        profile.setFacilityType(journey.facilityType());
        profile.getTreatments().clear();
        if (journey.treatments() != null) {
            profile.getTreatments().addAll(journey.treatments());
        }
        return toDto(healthProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public FertilityDTO findFertility(String userPid) {
        healthConsentService.requireGiven(userPid);
        return new FertilityDTO(healthProfileRepository.findById(userPid)
                .map(HealthProfile::getFertilityInfoInterest).orElse(null));
    }

    @Override
    public FertilityDTO saveFertility(String userPid, FertilityDTO choice) {
        Consent consent = healthConsentService.requireGiven(userPid);
        HealthProfile profile = profileToUpdate(userPid, consent);
        profile.setFertilityInfoInterest(choice.interested());
        healthProfileRepository.save(profile);
        return choice;
    }

    /** Profil existant ou nouveau, avec la version du consentement et la date de mise à jour. */
    private HealthProfile profileToUpdate(String userPid, Consent consent) {
        HealthProfile profile = healthProfileRepository.findById(userPid).orElseGet(() -> {
            HealthProfile created = new HealthProfile();
            created.setUser(consent.getUser());
            return created;
        });
        profile.setHealthConsentVersion(consent.getConsentVersion());
        profile.setUpdatedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        return profile;
    }

    private static HealthJourneyDTO toDto(HealthProfile profile) {
        return new HealthJourneyDTO(profile.getCancerType(), profile.getCarePhase(),
                profile.getDiagnosisPeriodBand(), profile.getDiagnosisYear(),
                Set.copyOf(profile.getTreatments()), profile.getFacilityType());
    }
}
