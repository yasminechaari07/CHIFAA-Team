package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.HealthProfile;

public interface HealthProfileRepository extends JpaRepository<HealthProfile, String> {
}
