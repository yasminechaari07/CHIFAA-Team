package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.SafetyEvent;

public interface SafetyEventRepository extends JpaRepository<SafetyEvent, String> {
}
