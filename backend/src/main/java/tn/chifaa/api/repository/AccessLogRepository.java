package tn.chifaa.api.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.AccessLog;

public interface AccessLogRepository extends JpaRepository<AccessLog, String> {

    /** Du plus récent au plus ancien ; un filtre null est ignoré. */
    @Query("select l from AccessLog l where (:staffId is null or l.staff.staffId = :staffId)"
            + " and (:action is null or l.action = :action)"
            + " and (:recordRef is null or l.recordRef = :recordRef)"
            + " and (:from is null or l.accessedAt >= :from)"
            + " order by l.accessedAt desc, l.logId")
    Page<AccessLog> search(@Param("staffId") String staffId, @Param("action") String action,
                           @Param("recordRef") String recordRef, @Param("from") String from, Pageable page);

    @Query("select distinct l.staff.staffId from AccessLog l order by l.staff.staffId")
    List<String> findStaffIds();
}
