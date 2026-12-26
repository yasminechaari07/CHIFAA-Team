package tn.chifaa.api.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import tn.chifaa.api.entity.KbItem;

/** Choisit la fiche la plus proche d'un message, en comparant leurs mots. */
public final class SheetSearch {

    /** Mots trop courants pour choisir une fiche. */
    private static final Set<String> COMMON_WORDS = Stream.of(
            "alors", "aussi", "avec", "avez", "avoir", "aux", "bonjour", "bonsoir", "car", "ces", "cette",
            "comment", "comme", "dans", "depuis", "des", "dois", "donc", "elle", "elles", "est", "etre",
            "faire", "fait", "faut", "ils", "les", "leur", "leurs", "mais", "merci", "mes", "moi", "mon",
            "nos", "notre", "nous", "ont", "ou", "par", "pas", "peut", "peux", "plus", "pour", "pourquoi",
            "puis", "quand", "que", "quel", "quelle", "quelles", "quels", "question", "questions", "qui",
            "quoi", "ressens", "sans", "savoir", "sens", "ses", "son", "sont", "suis", "sur", "tout", "tous",
            "toute", "toutes", "tres", "une", "veux", "voudrais", "aimerais", "aider", "aide", "vos",
            "votre", "vous",
            "كيف", "ماذا", "لماذا", "متى", "أين", "هل", "عن", "على", "إلى", "في", "من", "مع", "هذا", "هذه",
            "التي", "الذي", "أنا", "لدي", "عندي", "أريد", "سؤال", "مرحبا", "شكرا", "بعد", "قبل", "كان",
            "شنوة", "كيفاش", "نحب", "متاعي", "باش", "اللي", "وقت")
            .map(TextSearch::normalize).collect(Collectors.toUnmodifiableSet());

    private SheetSearch() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Vide si rien ne correspond vraiment : il faut la moitié des mots importants du message,
     * et un mot du titre, ou deux mots du texte (un seul si le message n'en a qu'un).
     * À égalité, la première fiche de la liste est choisie.
     */
    public static Optional<KbItem> best(String message, List<KbItem> sheets) {
        Set<String> words = words(message);
        KbItem best = null;
        long bestScore = 0;
        for (KbItem sheet : sheets) {
            Set<String> title = words(sheet.getTitle());
            Set<String> text = words(sheet.getContentText());
            long inTitle = words.stream().filter(word -> isIn(word, title)).count();
            long inText = words.stream().filter(word -> !isIn(word, title) && isIn(word, text)).count();
            boolean enough = (inTitle + inText) * 2 >= words.size()
                    && (inTitle > 0 || inText >= Math.min(2, words.size()));
            long score = inTitle * 3 + inText;
            if (enough && score > bestScore) {
                best = sheet;
                bestScore = score;
            }
        }
        return Optional.ofNullable(best);
    }

    /** Mots importants, sans accents, ni article arabe collé au mot. */
    private static Set<String> words(String text) {
        return Stream.of(TextSearch.normalize(text).split("[^\\p{L}\\p{N}]+"))
                .filter(word -> word.length() >= 3 && !COMMON_WORDS.contains(word))
                .filter(word -> word.chars().anyMatch(Character::isLetter))
                .map(word -> word.replaceFirst("^(وال|بال|فال|كال|لل|ال)(?=.{3})", ""))
                .collect(Collectors.toSet());
    }

    private static boolean isIn(String word, Set<String> sheetWords) {
        // « questions » trouve « question », « triste » trouve « tristesse ».
        String root = word.length() > 4 ? word.replaceFirst("[sx]$", "") : word;
        return sheetWords.stream().anyMatch(sheetWord -> sheetWord.startsWith(root)
                || sheetWord.length() >= 4 && word.startsWith(sheetWord)
                        && word.length() - sheetWord.length() <= 2);
    }
}
