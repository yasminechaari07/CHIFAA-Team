package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.GameAttempt;

public interface GameAttemptRepository extends JpaRepository<GameAttempt, String> {
}
