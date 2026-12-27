package tn.chifaa.api.service.serviceImpl;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.SafetyEvent;
import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.repository.SafetyEventRepository;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.security.StaffRole;
import tn.chifaa.api.service.AccessLogService;
import tn.chifaa.api.service.SafetyService;
import tn.chifaa.api.service.dto.SafetyEventDTO;
import tn.chifaa.api.service.dto.SafetyEventUpdateDTO;

@Service
@Transactional
public class SafetyServiceImpl implements SafetyService {

    private static final List<String> SEVERITIES = List.of("Critical", "High", "Medium", "Low");
    private static final String TABLE = "safety_events";
    private static final String PURPOSE = "Safety follow-up";

    private final SafetyEventRepository safetyEventRepository;
    private final StaffRepository staffRepository;
    private final AccessLogService accessLogService;

    public SafetyServiceImpl(SafetyEventRepository safetyEventRepository, StaffRepository staffRepository,
                             AccessLogService accessLogService) {
        this.safetyEventRepository = safetyEventRepository;
        this.staffRepository = staffRepository;
        this.accessLogService = accessLogService;
    }

    @Override
    public List<SafetyEventDTO> findEvents(String staffId) {
        accessLogService.record(staffId, TABLE, AccessLogService.WHOLE_LIST, "Read", PURPOSE);
        return safetyEventRepository.findAll().stream()
                .sorted(Comparator.comparingInt((SafetyEvent event) -> SEVERITIES.indexOf(event.getSeverity()))
                        .thenComparing(SafetyEvent::getFlaggedAt))
                .map(SafetyServiceImpl::toDto).toList();
    }

    @Override
    public SafetyEventDTO findEvent(String staffId, String eventId) {
        SafetyEvent event = getEvent(eventId);
        accessLogService.record(staffId, TABLE, eventId, "Read", PURPOSE);
        return toDto(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findReviewers() {
        return staffRepository.findByRoleAndActiveTrueOrderByStaffId(StaffRole.SAFETY_REVIEWER.dbCode()).stream()
                .map(Staff::getStaffId).toList();
    }

    @Override
    public SafetyEventDTO update(String staffId, String eventId, SafetyEventUpdateDTO update) {
        SafetyEvent event = getEvent(eventId);
        if (update.reviewerId() != null && !findReviewers().contains(update.reviewerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce référent n'existe pas");
        }
        boolean finished = update.status().equals("Resolved") || update.status().equals("Closed");
        if (!update.status().equals("Open") && update.reviewerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attribuez d'abord l'événement");
        }
        if (finished && update.actionTaken() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indiquez l'action menée");
        }

        event.setReviewer(update.reviewerId() == null ? null
                : staffRepository.getReferenceById(update.reviewerId()));
        event.setEventStatus(update.status());
        event.setActionTaken(update.actionTaken());
        if (!finished) {
            event.setResolvedAt(null); // Événement rouvert : le délai repart.
        } else if (event.getResolvedAt() == null) {
            event.setResolvedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        }
        accessLogService.record(staffId, TABLE, eventId, "Edit", PURPOSE);
        return toDto(event);
    }

    private SafetyEvent getEvent(String eventId) {
        return safetyEventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement introuvable"));
    }

    private static SafetyEventDTO toDto(SafetyEvent event) {
        Long minutes = event.getResolvedAt() == null ? null
                : Duration.between(Instant.parse(event.getFlaggedAt()), Instant.parse(event.getResolvedAt()))
                        .toMinutes();
        return new SafetyEventDTO(event.getEventId(),
                event.getUser() == null ? null : event.getUser().getUserPid(),
                event.getTriggerType(), event.getSeverity(), event.getEventStatus(),
                event.getReviewer() == null ? null : event.getReviewer().getStaffId(),
                event.getActionTaken(), event.getFlaggedAt(), event.getResolvedAt(), minutes);
    }
}
