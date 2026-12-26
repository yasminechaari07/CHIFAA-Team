package tn.chifaa.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.HealthCheckin;

public interface HealthCheckinRepository extends JpaRepository<HealthCheckin, String> {

    /** Du plus ancien au plus récent ; le même jour, dans l'ordre de saisie (rowid de SQLite). */
    @Query(value = "select * from health_checkins where user_pid = ?1 order by checkin_date, rowid",
            nativeQuery = true)
    List<HealthCheckin> findHistory(String userPid);
}
