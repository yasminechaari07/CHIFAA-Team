package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.chifaa.api.entity.AccessLog;
import tn.chifaa.api.repository.AccessLogRepository;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.service.AccessLogService;

@Service
public class AccessLogServiceImpl implements AccessLogService {

    private final AccessLogRepository accessLogRepository;
    private final StaffRepository staffRepository;

    public AccessLogServiceImpl(AccessLogRepository accessLogRepository, StaffRepository staffRepository) {
        this.accessLogRepository = accessLogRepository;
        this.staffRepository = staffRepository;
    }

    /** Dans la même transaction que l'accès : pas d'accès sans trace, ni de trace sans accès. */
    @Override
    @Transactional
    public void record(String staffId, String tableName, String recordRef, String action, String purpose) {
        AccessLog line = new AccessLog();
        line.setLogId(UUID.randomUUID().toString());
        line.setStaff(staffRepository.getReferenceById(staffId));
        line.setTableName(tableName);
        line.setRecordRef(recordRef);
        line.setAction(action);
        line.setPurpose(purpose);
        line.setAccessedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        accessLogRepository.save(line);
    }
}
