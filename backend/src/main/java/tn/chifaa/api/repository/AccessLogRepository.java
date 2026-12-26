package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.AccessLog;

public interface AccessLogRepository extends JpaRepository<AccessLog, String> {
}
