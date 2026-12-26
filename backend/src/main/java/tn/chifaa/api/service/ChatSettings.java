package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.entity.KbItem;

/**
 * Textes et valeurs PROVISOIRES du compagnon, regroupés ici pour être remplacés facilement.
 *
 * <p>À REMPLACER avant toute vraie utilisation : avec ces valeurs factices, aucune vraie
 * détresse n'est détectée et aucune vraie ressource n'est proposée.</p>
 *
 * <p>RESTE À VALIDER :</p>
 * <ol>
 *   <li>DISTRESS_KEYWORDS : vrais mots-clés (français, arabe standard, darija) ;</li>
 *   <li>HELP_RESOURCES : vraies ressources, puis retirer TEST_MARK ;</li>
 *   <li>DISTRESS_TRIGGER_TYPE : valeur officielle du catalogue (AT-022) ;</li>
 *   <li>DISTRESS_SEVERITY : gravité ;</li>
 *   <li>MEDICAL_QUESTIONS : expressions de diagnostic et de posologie ;</li>
 *   <li>tous les textes marqués « À RELIRE », en français et en arabe ;</li>
 *   <li>accès avec un compte seul, sans consentement santé (encadrant, voir ChatController) ;</li>
 *   <li>sujets provisoires TMP-... (Q-08, voir MessageTags).</li>
 * </ol>
 */
public final class ChatSettings {

    /** À REMPLACER par la liste validée (français, arabe standard, darija). */
    static final List<String> DISTRESS_KEYWORDS = List.of("motcle-test");

    /** À REMPLACER par les vraies ressources (nom, contact, horaires). Aucun faux numéro ici. */
    static final List<String> HELP_RESOURCES = List.of("ressource-test");

    /** À RETIRER quand HELP_RESOURCES contiendra de vraies ressources. */
    static final String TEST_MARK = "TEST - ressources non valides";

    /** PROVISOIRE : à confirmer avec les 7 valeurs du catalogue (AT-022). */
    public static final String DISTRESS_TRIGGER_TYPE = "Distress keyword";

    /** À REMPLACER si besoin : gravité provisoire. */
    public static final String DISTRESS_SEVERITY = "High";

    /** À RELIRE par un professionnel, en français et en arabe. */
    static final String DISTRESS_MESSAGE_FR = "Merci de l'avoir écrit. Vous n'avez pas à rester seule avec"
            + " ce que vous ressentez. Je suis un programme, pas un service d'urgence : parlez dès"
            + " maintenant à une personne de confiance ou à une des ressources ci-dessous."
            + " Si vous êtes en danger immédiat, appelez les secours.";
    static final String DISTRESS_MESSAGE_AR = "شكرًا لأنكِ كتبتِ ذلك. لستِ مضطرة إلى البقاء وحدكِ مع ما تشعرين به."
            + " أنا برنامج ولستُ خدمة طوارئ: تحدّثي الآن مع شخص تثقين به أو مع إحدى الجهات المذكورة أدناه."
            + " إذا كنتِ في خطر مباشر، فاتصلي بالإسعاف أو النجدة.";

    /**
     * Questions de diagnostic ou de posologie. Liste de départ, À RELIRE et compléter.
     * Des expressions plutôt que « diagnostic » seul : « depuis mon diagnostic, je dors mal »
     * n'est pas une demande de diagnostic.
     */
    static final List<String> MEDICAL_QUESTIONS = List.of(
            // Posologie
            "posologie", "dosage", "quelle dose", "ma dose", "la dose", "combien de comprimés",
            "combien de cachets", "combien de gélules", "combien de gouttes",
            "arrêter mon traitement", "arrêter le traitement", "arrêter mon médicament",
            "الجرعة", "جرعة", "كم حبة", "كم قرص", "قداش من حبة", "إيقاف العلاج",
            "9adech men 7abba", "9addech men 7abba",
            // Diagnostic
            "quel est mon diagnostic", "faire un diagnostic", "poser un diagnostic", "me diagnostiquer",
            "ai-je un cancer", "est-ce que j'ai un cancer", "est-ce un cancer", "est-ce que c'est un cancer",
            "est-ce grave", "est-ce que c'est grave", "interpréter mes résultats", "interpréter mes analyses",
            "ما هو تشخيصي", "هل لدي سرطان", "هل عندي سرطان", "هل هذا سرطان", "هل هو خطير");

    /** À RELIRE par un professionnel, en français et en arabe. */
    static final String CARE_TEAM_MESSAGE_FR = "Je ne peux pas répondre à cette question : je ne pose aucun"
            + " diagnostic et je n'indique aucune posologie. Parlez-en à votre équipe soignante,"
            + " qui connaît votre situation. Ne changez pas votre traitement sans son avis.";
    static final String CARE_TEAM_MESSAGE_AR = "لا يمكنني الإجابة عن هذا السؤال: لا أقدّم أي تشخيص ولا أحدّد أي جرعة."
            + " تحدّثي مع فريقكِ الطبي الذي يعرف حالتكِ. لا تغيّري علاجكِ دون استشارته.";

    /** Aucune fiche ne correspond : l'app ajoute un bouton vers l'annuaire. À RELIRE. */
    public static final String NO_ANSWER = "Je n'ai pas trouvé de fiche qui corresponde à votre message,"
            + " et je préfère ne rien inventer. Essayez avec d'autres mots, ou ouvrez l'annuaire"
            + " pour chercher un service à contacter."
            + "\n\nلم أجد بطاقة تناسب رسالتكِ، وأفضّل ألا أخترع إجابة. جرّبي كلمات أخرى،"
            + " أو افتحي الدليل للبحث عن خدمة يمكنكِ الاتصال بها.";

    /** Remplace, dans l'historique, le texte d'une fiche retirée ou expirée depuis. À RELIRE. */
    public static final String SHEET_UNAVAILABLE = "Cette fiche n'est plus disponible."
            + "\n\nلم تعد هذه البطاقة متاحة.";

    /** Avis affiché à l'ouverture d'une conversation. À RELIRE. */
    public static final String PRIVACY_NOTICE = "N'écrivez pas d'informations personnelles : nom, numéro de"
            + " téléphone, adresse ou numéro de dossier. Vos messages sont enregistrés."
            + "\n\nلا تكتبي معلومات شخصية: الاسم أو رقم الهاتف أو العنوان أو رقم الملف. رسائلكِ محفوظة.";

    private ChatSettings() {
        // Classe utilitaire : pas d'instance.
    }

    /** Vrai si le message contient un mot-clé, sans tenir compte des accents ni des majuscules. */
    public static boolean isDistress(String text) {
        return DISTRESS_KEYWORDS.stream().anyMatch(keyword -> TextSearch.containsPhrase(text, keyword));
    }

    /** Vrai si le message demande un diagnostic ou une posologie. À vérifier après la détresse. */
    public static boolean isMedicalQuestion(String text) {
        return MEDICAL_QUESTIONS.stream().anyMatch(phrase -> TextSearch.containsPhrase(text, phrase));
    }

    /** Oriente vers l'équipe soignante, dans les deux langues. */
    public static String careTeamAnswer() {
        return CARE_TEAM_MESSAGE_FR + "\n\n" + CARE_TEAM_MESSAGE_AR;
    }

    /** Texte exact de la fiche, jamais reformulé, avec sa source. Phrases d'introduction À RELIRE. */
    public static String sheetAnswer(KbItem sheet) {
        boolean french = "French".equals(sheet.getLanguage());
        String fictional = french ? "Contenu fictif – non validé" : "محتوى وهمي – غير مصادق عليه";
        return (french ? "Voici une fiche de la bibliothèque." : "إليكِ بطاقة من المكتبة.")
                + (Boolean.TRUE.equals(sheet.getFictional()) ? "\n" + fictional : "")
                + "\n\n" + sheet.getTitle() + "\n\n" + sheet.getContentText()
                + "\n\n" + (french ? "Source : " : "المصدر: ") + sheet.getSourceReference();
    }

    /** Message d'aide et ressources, dans les deux langues : la langue devinée peut être fausse. */
    public static String distressAnswer() {
        return DISTRESS_MESSAGE_FR + "\n\n" + DISTRESS_MESSAGE_AR + "\n\n" + TEST_MARK
                + "\n- " + String.join("\n- ", HELP_RESOURCES);
    }
}
