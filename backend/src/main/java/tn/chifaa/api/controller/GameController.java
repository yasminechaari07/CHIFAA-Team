package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.chifaa.api.service.GameModuleService;
import tn.chifaa.api.service.dto.GameModuleDTO;

/** Modules du jeu proposés aux utilisatrices. */
@RestController
@RequestMapping("/api/game/modules")
public class GameController {

    private final GameModuleService gameModuleService;

    public GameController(GameModuleService gameModuleService) {
        this.gameModuleService = gameModuleService;
    }

    @GetMapping
    public List<GameModuleDTO> findModules() {
        return gameModuleService.findActive();
    }
}
