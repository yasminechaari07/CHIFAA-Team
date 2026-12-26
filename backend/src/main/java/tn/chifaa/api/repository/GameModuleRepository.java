package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.GameModule;

public interface GameModuleRepository extends JpaRepository<GameModule, String> {
}
