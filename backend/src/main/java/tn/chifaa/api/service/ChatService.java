package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.ChatMessageDTO;
import tn.chifaa.api.service.dto.ChatSessionDTO;
import tn.chifaa.api.service.dto.NewChatSessionDTO;

/** Compagnon (M5). Une conversation d'une autre utilisatrice répond 404, comme si elle n'existait pas. */
public interface ChatService {

    NewChatSessionDTO openSession(String userPid);

    /** De la plus récente à la plus ancienne, sans les conversations vides. */
    List<ChatSessionDTO> findSessions(String userPid);

    /**
     * Enregistre le message et renvoie les messages ajoutés à la conversation. La détresse est
     * vérifiée avant toute autre réponse : elle crée un événement dans safety_events.
     */
    List<ChatMessageDTO> send(String userPid, String sessionId, String text);

    /** Du plus ancien au plus récent. */
    List<ChatMessageDTO> findMessages(String userPid, String sessionId);

    /** Note de 1 à 5, modifiable ; 404 si ce n'est pas une réponse de cette conversation. */
    void rate(String userPid, String sessionId, String messageId, int rating);
}
