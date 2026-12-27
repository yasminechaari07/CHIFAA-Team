package tn.chifaa.api.service.serviceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.GameModule;
import tn.chifaa.api.repository.GameModuleRepository;
import tn.chifaa.api.service.GameModuleService;
import tn.chifaa.api.service.dto.GameModuleDTO;

@Service
@Transactional
public class GameModuleServiceImpl implements GameModuleService {

    private final GameModuleRepository gameModuleRepository;

    public GameModuleServiceImpl(GameModuleRepository gameModuleRepository) {
        this.gameModuleRepository = gameModuleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GameModuleDTO> findActive() {
        return gameModuleRepository.findByActiveTrueOrderByModuleId().stream()
                .map(GameModuleServiceImpl::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GameModuleDTO> findAll() {
        return gameModuleRepository.findAllByOrderByModuleId().stream()
                .map(GameModuleServiceImpl::toDto).toList();
    }

    @Override
    public GameModuleDTO create(GameModuleDTO dto) {
        String max = gameModuleRepository.findMaxModuleId();
        int number = max == null ? 1 : Integer.parseInt(max.substring(3)) + 1;
        GameModule module = new GameModule();
        module.setModuleId(String.format("GM-%02d", number));
        copy(dto, module);
        return toDto(gameModuleRepository.save(module));
    }

    @Override
    public GameModuleDTO update(String moduleId, GameModuleDTO dto) {
        GameModule module = gameModuleRepository.findById(moduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module introuvable"));
        copy(dto, module);
        return toDto(module);
    }

    private static void copy(GameModuleDTO dto, GameModule module) {
        module.setTitle(dto.title().trim());
        module.setTopic(dto.topic());
        module.setActive(dto.active());
    }

    private static GameModuleDTO toDto(GameModule module) {
        return new GameModuleDTO(module.getModuleId(), module.getTitle(), module.getTopic(), module.getActive());
    }
}
