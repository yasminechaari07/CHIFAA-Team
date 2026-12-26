package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Size;
import tn.chifaa.api.service.LibraryService;
import tn.chifaa.api.service.dto.SheetDTO;
import tn.chifaa.api.service.dto.SheetSummaryDTO;

/** M4 : bibliothèque. Il faut un jeton de connexion, mais pas le consentement santé. */
@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/sheets")
    public List<SheetSummaryDTO> findSheets(@RequestParam(required = false) String topic,
                                            @RequestParam(required = false) String language,
                                            @RequestParam(required = false) @Size(max = 100) String q) {
        return libraryService.findSheets(topic, language, q);
    }

    @GetMapping("/sheets/{contentId}")
    public SheetDTO findSheet(@PathVariable String contentId) {
        return libraryService.findSheet(contentId);
    }
}
