package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.ChatSession;
import tn.chifaa.api.entity.KbItem;
import tn.chifaa.api.entity.Message;
import tn.chifaa.api.entity.SafetyEvent;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.ChatSessionRepository;
import tn.chifaa.api.repository.MessageRepository;
import tn.chifaa.api.repository.SafetyEventRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.ChatService;
import tn.chifaa.api.service.ChatSettings;
import tn.chifaa.api.service.LibraryService;
import tn.chifaa.api.service.MessageTags;
import tn.chifaa.api.service.dto.ChatMessageDTO;
import tn.chifaa.api.service.dto.ChatSessionDTO;
import tn.chifaa.api.service.dto.NewChatSessionDTO;

@Service
@Transactional
public class ChatServiceImpl implements ChatService {

    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SafetyEventRepository safetyEventRepository;
    private final LibraryService libraryService;

    public ChatServiceImpl(ChatSessionRepository chatSessionRepository, MessageRepository messageRepository,
                           UserRepository userRepository, SafetyEventRepository safetyEventRepository,
                           LibraryService libraryService) {
        this.chatSessionRepository = chatSessionRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.safetyEventRepository = safetyEventRepository;
        this.libraryService = libraryService;
    }

    @Override
    public NewChatSessionDTO openSession(String userPid) {
        User user = userRepository.findById(userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        ChatSession session = new ChatSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setUser(user);
        session.setChannel("App");
        session.setStartedAt(now());
        chatSessionRepository.save(session);
        return new NewChatSessionDTO(session.getSessionId(), session.getStartedAt(), ChatSettings.PRIVACY_NOTICE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatSessionDTO> findSessions(String userPid) {
        return chatSessionRepository.findHistory(userPid).stream()
                .flatMap(session -> messageRepository.findFirstMessage(session.getSessionId()).stream()
                        .map(first -> new ChatSessionDTO(session.getSessionId(), session.getStartedAt(),
                                first.getMessageText())))
                .toList();
    }

    @Override
    public List<ChatMessageDTO> send(String userPid, String sessionId, String text) {
        ChatSession session = getSession(userPid, sessionId);
        // Toujours en premier : aucune autre réponse n'est cherchée en cas de détresse.
        boolean distress = ChatSettings.isDistress(text);

        Message message = newMessage(session, "User", text.trim());
        message.setDetectedLanguage(MessageTags.language(text, session.getUser().getPreferredLanguage()));
        message.setTopicTag(MessageTags.topic(text));
        message.setDistressFlag(distress);
        messageRepository.save(message);
        if (distress) {
            return List.of(toDto(message), toDto(answerDistress(session)));
        }
        if (ChatSettings.isMedicalQuestion(text)) {
            return List.of(toDto(message), toDto(saveBilingualAnswer(session, ChatSettings.careTeamAnswer())));
        }
        KbItem sheet = libraryService.findAnswer(text, message.getDetectedLanguage()).orElse(null);
        if (sheet == null) {
            return List.of(toDto(message), toDto(saveBilingualAnswer(session, ChatSettings.NO_ANSWER)));
        }
        if (message.getTopicTag() == null) {
            message.setTopicTag(sheet.getTopic());
        }
        return List.of(toDto(message), toDto(answerWithSheet(session, sheet)));
    }

    private Message answerWithSheet(ChatSession session, KbItem sheet) {
        Message answer = newMessage(session, "AI", ChatSettings.sheetAnswer(sheet));
        answer.setContent(sheet);
        answer.setDetectedLanguage(sheet.getLanguage());
        answer.setTopicTag(sheet.getTopic());
        return messageRepository.save(answer);
    }

    /** Événement à suivre par l'équipe, puis message d'aide avec les ressources. */
    private Message answerDistress(ChatSession session) {
        SafetyEvent event = new SafetyEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setUser(session.getUser());
        event.setSession(session);
        event.setTriggerType(ChatSettings.DISTRESS_TRIGGER_TYPE);
        event.setSeverity(ChatSettings.DISTRESS_SEVERITY);
        event.setActionTaken("Resource shared");
        event.setEventStatus("Open");
        event.setFlaggedAt(now());
        safetyEventRepository.save(event);

        return saveBilingualAnswer(session, ChatSettings.distressAnswer());
    }

    /** Message type, écrit en français et en arabe. */
    private Message saveBilingualAnswer(ChatSession session, String text) {
        Message answer = newMessage(session, "AI", text);
        answer.setDetectedLanguage("Mixed");
        return messageRepository.save(answer);
    }

    private static Message newMessage(ChatSession session, String senderRole, String text) {
        Message message = new Message();
        message.setMessageId(UUID.randomUUID().toString());
        message.setSession(session);
        message.setSenderRole(senderRole);
        message.setMessageTimestamp(now());
        message.setMessageText(text);
        return message;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> findMessages(String userPid, String sessionId) {
        getSession(userPid, sessionId);
        return messageRepository.findConversation(sessionId).stream().map(this::toDto).toList();
    }

    @Override
    public void rate(String userPid, String sessionId, String messageId, int rating) {
        getSession(userPid, sessionId);
        messageRepository.findByMessageIdAndSessionSessionIdAndSenderRole(messageId, sessionId, "AI")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réponse introuvable"))
                .setUserFeedback(rating);
    }

    private ChatSession getSession(String userPid, String sessionId) {
        return chatSessionRepository.findBySessionIdAndUserUserPid(sessionId, userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable"));
    }

    private static String now() {
        return Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

    private ChatMessageDTO toDto(Message message) {
        String text = message.getMessageText();
        String contentId = message.getContent() == null ? null : message.getContent().getContentId();
        // Une fiche retirée ou expirée depuis ne doit plus se lire, même dans l'historique.
        if (contentId != null && !libraryService.isVisible(contentId)) {
            contentId = null;
            text = ChatSettings.SHEET_UNAVAILABLE;
        }
        return new ChatMessageDTO(message.getMessageId(), message.getSenderRole(), message.getMessageTimestamp(),
                text, message.getDetectedLanguage(), message.getTopicTag(), message.getDistressFlag(),
                contentId, ChatSettings.NO_ANSWER.equals(text), message.getUserFeedback());
    }
}
