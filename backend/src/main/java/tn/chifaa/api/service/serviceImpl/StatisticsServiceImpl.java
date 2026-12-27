package tn.chifaa.api.service.serviceImpl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.AccessLogService;
import tn.chifaa.api.service.SmallGroups;
import tn.chifaa.api.service.StatisticsService;
import tn.chifaa.api.service.dto.StatisticsDTO;

@Service
@Transactional
public class StatisticsServiceImpl implements StatisticsService {

    private final UserRepository userRepository;
    private final AccessLogService accessLogService;

    public StatisticsServiceImpl(UserRepository userRepository, AccessLogService accessLogService) {
        this.userRepository = userRepository;
        this.accessLogService = accessLogService;
    }

    /** Les petits groupes sont retirés ici : ils ne quittent jamais le serveur. */
    @Override
    public StatisticsDTO findStatistics(String staffId) {
        accessLogService.record(staffId, "statistics", AccessLogService.WHOLE_LIST, "Read", "Analysis");
        long users = userRepository.count();
        return new StatisticsDTO(users < SmallGroups.MIN ? null : users,
                SmallGroups.ofPartition(users, userRepository.countByAgeBand()),
                SmallGroups.ofPartition(users, userRepository.countByLanguage()),
                SmallGroups.ofPartition(users, userRepository.countByGovernorate()),
                SmallGroups.ofIndependent(users, userRepository.countByGivenConsent()),
                SmallGroups.ofIndependent(users, userRepository.countByRequestType()));
    }
}
