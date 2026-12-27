package tn.chifaa.api.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.DataRequest;

public interface DataRequestRepository extends JpaRepository<DataRequest, String> {

    List<DataRequest> findByUserUserPidOrderByReceivedAtDescRequestIdDesc(String userPid);

    List<DataRequest> findByUserUserPidAndClosedAtIsNull(String userPid);

    boolean existsByUserUserPidAndRecordTypeAndClosedAtIsNull(String userPid, String recordType);

    @Query("select r.requestId from DataRequest r")
    List<String> findAllIds();
}
