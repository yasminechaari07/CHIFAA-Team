package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.HealthCheckin;

public interface HealthCheckinRepository extends JpaRepository<HealthCheckin, String> {
}
