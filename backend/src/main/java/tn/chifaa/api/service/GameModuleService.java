package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.GameModuleDTO;

/** Modules du jeu. */
public interface GameModuleService {

    /** Modules proposés aux utilisatrices. */
    List<GameModuleDTO> findActive();

    /** Tous les modules, pour l'équipe contenu. */
    List<GameModuleDTO> findAll();

    GameModuleDTO create(GameModuleDTO module);

    GameModuleDTO update(String moduleId, GameModuleDTO module);
}
