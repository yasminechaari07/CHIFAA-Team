package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.DataRequest;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.DataRequestRepository;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.AccessLogService;
import tn.chifaa.api.service.DataRequestService;
import tn.chifaa.api.service.dto.DataRequestClosingDTO;
import tn.chifaa.api.service.dto.DataRequestDTO;
import tn.chifaa.api.service.dto.MyDataRequestDTO;

@Service
@Transactional
public class DataRequestServiceImpl implements DataRequestService {

    private static final String TABLE = "data_requests";
    private static final String PURPOSE = "Support";
    private static final String INCIDENT = "Incident / breach";
    private static final String DELETION = "Deletion request";
    private static final String DELETED = "Compte supprimé définitivement.";

    private final DataRequestRepository dataRequestRepository;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;
    private final AccessLogService accessLogService;

    public DataRequestServiceImpl(DataRequestRepository dataRequestRepository, UserRepository userRepository,
                                  StaffRepository staffRepository, AccessLogService accessLogService) {
        this.dataRequestRepository = dataRequestRepository;
        this.userRepository = userRepository;
        this.staffRepository = staffRepository;
        this.accessLogService = accessLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MyDataRequestDTO> findMine(String userPid) {
        return dataRequestRepository.findByUserUserPidOrderByReceivedAtDescRequestIdDesc(userPid).stream()
                .map(DataRequestServiceImpl::toMyDto).toList();
    }

    @Override
    public MyDataRequestDTO create(String userPid, String type) {
        User user = userRepository.findById(userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        if (dataRequestRepository.existsByUserUserPidAndRecordTypeAndClosedAtIsNull(userPid, type)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande est déjà en cours");
        }
        DataRequest request = new DataRequest();
        request.setRequestId(nextId());
        request.setUser(user);
        request.setRecordType(type);
        request.setStatus(DataRequest.PENDING);
        request.setReceivedAt(now());
        return toMyDto(dataRequestRepository.save(request));
    }

    @Override
    public List<DataRequestDTO> findAll(String staffId) {
        accessLogService.record(staffId, TABLE, AccessLogService.WHOLE_LIST, "Read", PURPOSE);
        return dataRequestRepository.findAll().stream()
                .sorted(Comparator.comparing((DataRequest request) -> request.getClosedAt() != null)
                        .thenComparing(DataRequest::getReceivedAt))
                .map(DataRequestServiceImpl::toDto).toList();
    }

    @Override
    public DataRequestDTO find(String staffId, String requestId) {
        DataRequest request = getRequest(requestId);
        accessLogService.record(staffId, TABLE, requestId, "Read", PURPOSE);
        return toDto(request);
    }

    @Override
    public DataRequestDTO take(String staffId, String requestId) {
        DataRequest request = getOpenRequest(requestId);
        request.setHandledBy(staffRepository.getReferenceById(staffId));
        request.setStatus(DataRequest.IN_PROGRESS);
        accessLogService.record(staffId, TABLE, requestId, "Edit", PURPOSE);
        return toDto(request);
    }

    @Override
    public DataRequestDTO close(String staffId, String requestId, DataRequestClosingDTO closing) {
        DataRequest request = getOpenRequest(requestId);
        if (closing.inpdpNotified() && !INCIDENT.equals(request.getRecordType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'INPDP est prévenue seulement d'un incident");
        }
        request.setHandledBy(staffRepository.getReferenceById(staffId));
        request.setOutcome(closing.outcome().trim());
        request.setInpdpNotified(closing.inpdpNotified());
        request.setStatus(DataRequest.CLOSED);
        request.setClosedAt(now());
        accessLogService.record(staffId, TABLE, requestId, "Edit", PURPOSE);
        return toDto(request);
    }

    /** Tout se fait dans la même transaction : soit le compte est effacé et tracé, soit rien ne change. */
    @Override
    public DataRequestDTO deleteAccount(String staffId, String requestId, String confirmation) {
        DataRequest request = getOpenRequest(requestId);
        if (!DELETION.equals(request.getRecordType()) || request.getUser() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce n'est pas une demande de suppression");
        }
        if (request.getHandledBy() == null || !staffId.equals(request.getHandledBy().getStaffId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Prenez d'abord la demande en charge");
        }
        if (!requestId.equals(confirmation)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le numéro de la demande ne correspond pas");
        }
        String userPid = request.getUser().getUserPid();
        for (DataRequest open : dataRequestRepository.findByUserUserPidAndClosedAtIsNull(userPid)) {
            open.setHandledBy(staffRepository.getReferenceById(staffId));
            open.setOutcome(DELETED);
            open.setStatus(DataRequest.CLOSED);
            open.setClosedAt(now());
        }
        // Le journal garde le numéro de la demande, pas l'identifiant du compte effacé.
        accessLogService.record(staffId, "users", requestId, "Delete", PURPOSE);
        userRepository.deleteAccount(userPid);
        return toDto(getRequest(requestId));
    }

    private DataRequest getRequest(String requestId) {
        return dataRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
    }

    private DataRequest getOpenRequest(String requestId) {
        DataRequest request = getRequest(requestId);
        if (request.getClosedAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande est déjà traitée");
        }
        return request;
    }

    /** Premier numéro libre : le format 'REQ-001' de schema.sql s'arrête à 999. */
    private String nextId() {
        List<String> used = dataRequestRepository.findAllIds();
        return IntStream.rangeClosed(1, 999).mapToObj(number -> String.format("REQ-%03d", number))
                .filter(id -> !used.contains(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INSUFFICIENT_STORAGE,
                        "Plus aucun numéro de demande libre"));
    }

    private static String now() {
        return Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

    private static DataRequestDTO toDto(DataRequest request) {
        // user_pid est vide si le compte a été supprimé.
        return new DataRequestDTO(request.getRequestId(),
                request.getUser() == null ? null : request.getUser().getUserPid(),
                request.getRecordType(), request.getStatus(), request.getReceivedAt(), request.getClosedAt(),
                request.getHandledBy() == null ? null : request.getHandledBy().getStaffId(),
                request.getOutcome(), request.getInpdpNotified());
    }

    private static MyDataRequestDTO toMyDto(DataRequest request) {
        return new MyDataRequestDTO(request.getRequestId(), request.getRecordType(), request.getStatus(),
                request.getReceivedAt(), request.getHandledBy() != null, request.getClosedAt(), request.getOutcome());
    }
}
