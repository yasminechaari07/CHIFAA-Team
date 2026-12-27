package tn.chifaa.api.service.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * M7 : toutes les données d'une utilisatrice, pour son propre export.
 * Sans les empreintes techniques, les codes du personnel ni les événements de sécurité internes.
 */
public record DataExportDTO(
        String exportedAt,
        UserDTO profile,
        /** Numéro et surnom déchiffrés ; null si le compte n'a pas d'identité. */
        IdentityDTO identity,
        List<ConsentDTO> consents,
        /** null si « Mon parcours » n'a jamais été rempli. */
        Health healthProfile,
        List<HealthCheckinDTO> healthCheckins,
        List<Conversation> conversations,
        List<Game> gameAttempts,
        List<Survey> surveys,
        List<MyDataRequestDTO> requests
) {
    public record Health(HealthJourneyDTO journey, Boolean fertilityInfoInterest, String updatedAt) {
    }

    public record Conversation(String startedAt, String endedAt, String channel, List<ChatLine> messages) {
    }

    public record ChatLine(String sentAt, String sender, String text, Integer rating) {
    }

    public record Game(String module, Integer attemptNumber, Integer preScore, Integer quizScore,
                       String completionStatus, String completedAt) {
    }

    public record Survey(String wave, String date, String timeSinceDiagnosis, BigDecimal qualityOfLifeScore,
                         Integer satisfaction, String comments, Set<String> unmetNeeds,
                         Set<String> supportSources) {
    }
}
