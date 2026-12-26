package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.ChatService;
import tn.chifaa.api.service.dto.ChatFeedbackDTO;
import tn.chifaa.api.service.dto.ChatMessageDTO;
import tn.chifaa.api.service.dto.ChatMessageRequestDTO;
import tn.chifaa.api.service.dto.ChatSessionDTO;
import tn.chifaa.api.service.dto.NewChatSessionDTO;

/**
 * M5 : compagnon. L'identifiant vient toujours du jeton, jamais de l'app.
 *
 * <p>PROVISOIRE, à confirmer par l'encadrant : un compte suffit, le consentement santé n'est pas demandé.</p>
 */
@RestController
@RequestMapping("/api/chat/sessions")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NewChatSessionDTO openSession(@AuthenticationPrincipal Jwt token) {
        return chatService.openSession(token.getSubject());
    }

    @GetMapping
    public List<ChatSessionDTO> findSessions(@AuthenticationPrincipal Jwt token) {
        return chatService.findSessions(token.getSubject());
    }

    @PostMapping("/{sessionId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ChatMessageDTO> send(@AuthenticationPrincipal Jwt token, @PathVariable String sessionId,
                                     @Valid @RequestBody ChatMessageRequestDTO request) {
        return chatService.send(token.getSubject(), sessionId, request.text());
    }

    @GetMapping("/{sessionId}/messages")
    public List<ChatMessageDTO> findMessages(@AuthenticationPrincipal Jwt token, @PathVariable String sessionId) {
        return chatService.findMessages(token.getSubject(), sessionId);
    }

    @PutMapping("/{sessionId}/messages/{messageId}/feedback")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rate(@AuthenticationPrincipal Jwt token, @PathVariable String sessionId,
                     @PathVariable String messageId, @Valid @RequestBody ChatFeedbackDTO feedback) {
        chatService.rate(token.getSubject(), sessionId, messageId, feedback.rating());
    }
}
