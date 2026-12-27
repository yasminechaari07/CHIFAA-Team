package tn.chifaa.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.GameModule;

public interface GameModuleRepository extends JpaRepository<GameModule, String> {

    List<GameModule> findByActiveTrueOrderByModuleId();

    List<GameModule> findAllByOrderByModuleId();

    /** Plus grand identifiant 'GM-04' existant, ou null si la table est vide. */
    @Query("select max(g.moduleId) from GameModule g")
    String findMaxModuleId();
}
