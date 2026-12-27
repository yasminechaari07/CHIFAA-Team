package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.GameModuleService;
import tn.chifaa.api.service.SheetWorkflowService;
import tn.chifaa.api.service.StaffDirectoryService;
import tn.chifaa.api.service.dto.GameModuleDTO;
import tn.chifaa.api.service.dto.ServiceEditDTO;
import tn.chifaa.api.service.dto.ServiceVerificationDTO;
import tn.chifaa.api.service.dto.SheetEditDTO;
import tn.chifaa.api.service.dto.StaffServiceDTO;
import tn.chifaa.api.service.dto.StaffSheetDTO;

/**
 * Espace Équipe contenu : fiches (B2), annuaire (B4) et modules du jeu.
 * Rôle vérifié dans SecurityConfig. L'approbation d'une fiche n'est volontairement pas ici.
 */
@RestController
@RequestMapping("/api/staff/content")
public class ContentController {

    private final SheetWorkflowService sheetWorkflowService;
    private final StaffDirectoryService staffDirectoryService;
    private final GameModuleService gameModuleService;

    public ContentController(SheetWorkflowService sheetWorkflowService,
                             StaffDirectoryService staffDirectoryService, GameModuleService gameModuleService) {
        this.sheetWorkflowService = sheetWorkflowService;
        this.staffDirectoryService = staffDirectoryService;
        this.gameModuleService = gameModuleService;
    }

    @GetMapping("/sheets")
    public List<StaffSheetDTO> findSheets(@RequestParam(required = false) String status) {
        return sheetWorkflowService.findSheets(status);
    }

    @GetMapping("/sheets/{contentId}")
    public StaffSheetDTO findSheet(@PathVariable String contentId) {
        return sheetWorkflowService.findSheet(contentId);
    }

    @PostMapping("/sheets")
    @ResponseStatus(HttpStatus.CREATED)
    public StaffSheetDTO createSheet(@Valid @RequestBody SheetEditDTO sheet) {
        return sheetWorkflowService.create(sheet);
    }

    @PutMapping("/sheets/{contentId}")
    public StaffSheetDTO updateSheet(@PathVariable String contentId, @Valid @RequestBody SheetEditDTO sheet) {
        return sheetWorkflowService.update(contentId, sheet);
    }

    @GetMapping("/services")
    public List<StaffServiceDTO> findServices() {
        return staffDirectoryService.findServices();
    }

    @GetMapping("/services/{orgId}")
    public StaffServiceDTO findService(@PathVariable String orgId) {
        return staffDirectoryService.findService(orgId);
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public StaffServiceDTO createService(@Valid @RequestBody ServiceEditDTO service) {
        return staffDirectoryService.create(service);
    }

    @PutMapping("/services/{orgId}")
    public StaffServiceDTO updateService(@PathVariable String orgId, @Valid @RequestBody ServiceEditDTO service) {
        return staffDirectoryService.update(orgId, service);
    }

    @PostMapping("/services/{orgId}/verify")
    public StaffServiceDTO verifyService(@PathVariable String orgId,
                                         @Valid @RequestBody ServiceVerificationDTO verification) {
        return staffDirectoryService.verify(orgId, verification.verificationMethod());
    }

    @GetMapping("/modules")
    public List<GameModuleDTO> findModules() {
        return gameModuleService.findAll();
    }

    @PostMapping("/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public GameModuleDTO createModule(@Valid @RequestBody GameModuleDTO module) {
        return gameModuleService.create(module);
    }

    @PutMapping("/modules/{moduleId}")
    public GameModuleDTO updateModule(@PathVariable String moduleId, @Valid @RequestBody GameModuleDTO module) {
        return gameModuleService.update(moduleId, module);
    }
}
