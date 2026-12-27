package tn.chifaa.api.service.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.HealthProfile;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.ChatSessionRepository;
import tn.chifaa.api.repository.GameAttemptRepository;
import tn.chifaa.api.repository.HealthCheckinRepository;
import tn.chifaa.api.repository.HealthProfileRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.repository.MessageRepository;
import tn.chifaa.api.repository.SurveyResponseRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.security.IdentityCrypto;
import tn.chifaa.api.service.ConsentService;
import tn.chifaa.api.service.DataExportService;
import tn.chifaa.api.service.DataRequestService;
import tn.chifaa.api.service.dto.DataExportDTO;
import tn.chifaa.api.service.dto.IdentityDTO;
import tn.chifaa.api.service.mapper.UserMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lit directement les tables, sans passer par HealthConsentService : ses données de santé
 * restent les siennes, même après le retrait du consentement santé.
 */
@Service
@Transactional(readOnly = true)
public class DataExportServiceImpl implements DataExportService {

    /** Marque UTF-8 : sans elle, Excel affiche mal les accents et l'arabe. */
    private static final String BOM = "\uFEFF";
    /** Séparateur attendu par Excel en français. */
    private static final char SEPARATOR = ';';

    private final UserRepository userRepository;
    private final IdentityRepository identityRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final HealthCheckinRepository healthCheckinRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final MessageRepository messageRepository;
    private final GameAttemptRepository gameAttemptRepository;
    private final SurveyResponseRepository surveyResponseRepository;
    private final ConsentService consentService;
    private final DataRequestService dataRequestService;
    private final UserMapper userMapper;
    private final IdentityCrypto crypto;
    private final JsonMapper jsonMapper;

    public DataExportServiceImpl(UserRepository userRepository, IdentityRepository identityRepository,
                                 HealthProfileRepository healthProfileRepository,
                                 HealthCheckinRepository healthCheckinRepository,
                                 ChatSessionRepository chatSessionRepository, MessageRepository messageRepository,
                                 GameAttemptRepository gameAttemptRepository,
                                 SurveyResponseRepository surveyResponseRepository,
                                 ConsentService consentService, DataRequestService dataRequestService,
                                 UserMapper userMapper, IdentityCrypto crypto, JsonMapper jsonMapper) {
        this.userRepository = userRepository;
        this.identityRepository = identityRepository;
        this.healthProfileRepository = healthProfileRepository;
        this.healthCheckinRepository = healthCheckinRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.messageRepository = messageRepository;
        this.gameAttemptRepository = gameAttemptRepository;
        this.surveyResponseRepository = surveyResponseRepository;
        this.consentService = consentService;
        this.dataRequestService = dataRequestService;
        this.userMapper = userMapper;
        this.crypto = crypto;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public byte[] exportJson(String userPid) {
        return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(collect(userPid));
    }

    /** Même contenu que le JSON : les deux formats ne peuvent pas diverger. */
    @Override
    public byte[] exportCsv(String userPid) {
        StringBuilder csv = new StringBuilder(BOM);
        addLine(csv, "section", "enregistrement", "champ", "valeur");
        JsonNode export = jsonMapper.valueToTree(collect(userPid));
        for (Map.Entry<String, JsonNode> section : export.properties()) {
            JsonNode content = section.getValue();
            if (content.isArray()) {
                for (int i = 0; i < content.size(); i++) {
                    addFields(csv, section.getKey(), String.valueOf(i + 1), "", content.get(i));
                }
            } else {
                addFields(csv, section.getKey(), "1", "", content);
            }
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private DataExportDTO collect(String userPid) {
        User user = userRepository.findById(userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        return new DataExportDTO(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                userMapper.toDto(user),
                identityRepository.findByUserUserPid(userPid)
                        .map(identity -> new IdentityDTO(crypto.decrypt(identity.getPhoneNumberEnc()),
                                identity.getDisplayNameEnc() == null ? ""
                                        : crypto.decrypt(identity.getDisplayNameEnc())))
                        .orElse(null),
                consentService.findMine(userPid),
                healthProfileRepository.findById(userPid).map(DataExportServiceImpl::toHealth).orElse(null),
                healthCheckinRepository.findHistory(userPid).stream()
                        .map(HealthCheckinServiceImpl::toDto).toList(),
                chatSessionRepository.findHistory(userPid).stream()
                        .map(session -> new DataExportDTO.Conversation(session.getStartedAt(), session.getEndedAt(),
                                session.getChannel(), messagesOf(session.getSessionId())))
                        .toList(),
                gameAttemptRepository.findByUserUserPidOrderByModuleModuleIdAscAttemptNumberAsc(userPid).stream()
                        .map(attempt -> new DataExportDTO.Game(attempt.getModule().getTitle(),
                                attempt.getAttemptNumber(), attempt.getPreScore(), attempt.getQuizScore(),
                                attempt.getCompletionStatus(), attempt.getCompletedAt()))
                        .toList(),
                surveyResponseRepository.findByUserUserPidOrderBySurveyDateAsc(userPid).stream()
                        .map(survey -> new DataExportDTO.Survey(survey.getSurveyWave(), survey.getSurveyDate(),
                                survey.getTimeSinceDiagnosisBand(), survey.getQualityOfLifeScore(),
                                survey.getChifaaSatisfaction(), survey.getOpenComments(),
                                Set.copyOf(survey.getUnmetNeeds()), Set.copyOf(survey.getSupportSources())))
                        .toList(),
                dataRequestService.findMine(userPid));
    }

    private static DataExportDTO.Health toHealth(HealthProfile profile) {
        return new DataExportDTO.Health(HealthJourneyServiceImpl.toDto(profile),
                profile.getFertilityInfoInterest(), profile.getUpdatedAt());
    }

    private List<DataExportDTO.ChatLine> messagesOf(String sessionId) {
        return messageRepository.findConversation(sessionId).stream()
                .map(message -> new DataExportDTO.ChatLine(message.getMessageTimestamp(), message.getSenderRole(),
                        message.getMessageText(), message.getUserFeedback()))
                .toList();
    }

    /** Un objet devient plusieurs lignes ; un champ imbriqué s'écrit « messages.2.text ». */
    private static void addFields(StringBuilder csv, String section, String record, String field, JsonNode value) {
        if (value.isNull()) {
            return; // Sans réponse : pas de ligne.
        }
        String prefix = field.isEmpty() ? "" : field + ".";
        if (value.isObject()) {
            for (Map.Entry<String, JsonNode> child : value.properties()) {
                addFields(csv, section, record, prefix + child.getKey(), child.getValue());
            }
        } else if (value.isArray() && !value.isEmpty() && value.get(0).isObject()) {
            for (int i = 0; i < value.size(); i++) {
                addFields(csv, section, record, prefix + (i + 1), value.get(i));
            }
        } else if (value.isArray()) {
            List<String> items = new ArrayList<>();
            value.forEach(item -> items.add(item.asString()));
            addLine(csv, section, record, field, String.join(", ", items));
        } else {
            addLine(csv, section, record, field, value.asString());
        }
    }

    private static void addLine(StringBuilder csv, String... cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                csv.append(SEPARATOR);
            }
            csv.append('"').append(safe(cells[i]).replace("\"", "\"\"")).append('"');
        }
        csv.append("\r\n");
    }

    /** Une apostrophe empêche un tableur d'exécuter un texte comme une formule (« =... », « +... »). */
    private static String safe(String text) {
        return !text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0 ? "'" + text : text;
    }
}
