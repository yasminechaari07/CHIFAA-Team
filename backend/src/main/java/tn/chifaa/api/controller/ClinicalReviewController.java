package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.SheetWorkflowService;
import tn.chifaa.api.service.dto.SheetApprovalDTO;
import tn.chifaa.api.service.dto.StaffSheetDTO;

/** Espace Relecteur clinique (B2). Rôle vérifié dans SecurityConfig. */
@RestController
@RequestMapping("/api/staff/review/sheets")
public class ClinicalReviewController {

    private final SheetWorkflowService sheetWorkflowService;

    public ClinicalReviewController(SheetWorkflowService sheetWorkflowService) {
        this.sheetWorkflowService = sheetWorkflowService;
    }

    @GetMapping
    public List<StaffSheetDTO> findSheets(@RequestParam(required = false) String status) {
        return sheetWorkflowService.findSheets(status);
    }

    @GetMapping("/{contentId}")
    public StaffSheetDTO findSheet(@PathVariable String contentId) {
        return sheetWorkflowService.findSheet(contentId);
    }

    @PostMapping("/{contentId}/approve")
    public StaffSheetDTO approve(@AuthenticationPrincipal Jwt token, @PathVariable String contentId,
                                 @Valid @RequestBody SheetApprovalDTO approval) {
        return sheetWorkflowService.approve(contentId, token.getSubject(), approval);
    }

    @PostMapping("/{contentId}/retire")
    public StaffSheetDTO retire(@AuthenticationPrincipal Jwt token, @PathVariable String contentId) {
        return sheetWorkflowService.retire(contentId, token.getSubject());
    }
}
