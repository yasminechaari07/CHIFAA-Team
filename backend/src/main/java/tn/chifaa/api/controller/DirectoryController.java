package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tn.chifaa.api.service.DirectoryService;
import tn.chifaa.api.service.dto.ServiceDTO;

/** M6 : annuaire. Il faut un jeton de connexion, mais pas le consentement santé. */
@RestController
@RequestMapping("/api/directory/services")
public class DirectoryController {

    private final DirectoryService directoryService;

    public DirectoryController(DirectoryService directoryService) {
        this.directoryService = directoryService;
    }

    @GetMapping
    public List<ServiceDTO> findServices(@RequestParam(required = false) String governorate,
                                         @RequestParam(required = false) String serviceType) {
        return directoryService.findServices(governorate, serviceType);
    }

    @GetMapping("/{orgId}")
    public ServiceDTO findService(@PathVariable String orgId) {
        return directoryService.findService(orgId);
    }
}
