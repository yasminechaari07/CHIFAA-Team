package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Bibliothèque : ce que la liste montre, et surtout ce qu'elle cache. Fiches fictives. */
@SpringBootTest
@AutoConfigureMockMvc
class LibraryTest {

    private static final LocalDate TODAY = LocalDate.now(ZoneId.of("Africa/Tunis"));

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-library-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void onlyTheSheetsOfThisTest() {
        jdbc.update("delete from kb_items");
    }

    private void add(String id, String topic, String language, String status, LocalDate expiryDate) {
        jdbc.update("insert into kb_items (content_id, title, topic, content_text, language, source_type,"
                        + " source_reference, content_version, approval_status, review_date, expiry_date)"
                        + " values (?, ?, ?, 'Texte fictif', ?, 'TMP-SOURCE', 'Source fictive', 'v1.0', ?, ?, ?)",
                id, "Fiche fictive " + id, topic, language, status, TODAY.minusYears(1).toString(),
                expiryDate == null ? null : expiryDate.toString());
    }

    private ResultActions list(String filters) throws Exception {
        return mvc.perform(get("/api/library/sheets" + filters).with(jwt())).andExpect(status().isOk());
    }

    @Test
    void onlyApprovedAndNotExpiredSheetsAreListed() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", TODAY.plusMonths(1));
        add("KB-0002", "TMP-A", "French", "Draft", TODAY.plusMonths(1));
        add("KB-0003", "TMP-A", "French", "Retired", TODAY.plusMonths(1));
        add("KB-0004", "TMP-A", "French", "Clinically approved", TODAY.minusDays(1));
        list("").andExpect(jsonPath("$[*].contentId", contains("KB-0001")))
                .andExpect(jsonPath("$[0].title").value("Fiche fictive KB-0001"))
                .andExpect(jsonPath("$[0].fictional").value(true))
                .andExpect(jsonPath("$[0].contentText").doesNotExist());
    }

    @Test
    void approvedSheetWithoutExpiryDateIsListed() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", null);
        add("KB-0002", "TMP-A", "French", "Draft", null);
        add("KB-0003", "TMP-A", "French", "Retired", null);
        list("").andExpect(jsonPath("$[*].contentId", contains("KB-0001")));
    }

    @Test
    void sheetIsStillListedOnItsExpiryDay() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", TODAY);
        list("").andExpect(jsonPath("$[*].contentId", contains("KB-0001")));
    }

    @Test
    void filtersCombineAndNeverShowHiddenSheets() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", null);
        add("KB-0002", "TMP-A", "MSA", "Clinically approved", null);
        add("KB-0003", "TMP-B", "French", "Clinically approved", null);
        add("KB-0004", "TMP-A", "French", "Draft", null);
        add("KB-0005", "TMP-A", "French", "Clinically approved", TODAY.minusDays(1));
        list("?topic=TMP-A").andExpect(jsonPath("$[*].contentId", contains("KB-0001", "KB-0002")));
        list("?language=French").andExpect(jsonPath("$[*].contentId", contains("KB-0001", "KB-0003")));
        list("?topic=TMP-A&language=French").andExpect(jsonPath("$[*].contentId", contains("KB-0001")));
        list("?topic=TMP-INCONNU").andExpect(jsonPath("$", empty()));
    }

    @Test
    void noTokenMeansUnauthorized() throws Exception {
        mvc.perform(get("/api/library/sheets")).andExpect(status().isUnauthorized());
    }

    private ResultActions read(String contentId) throws Exception {
        return mvc.perform(get("/api/library/sheets/" + contentId).with(jwt()));
    }

    @Test
    void approvedSheetIsReadWithItsDetails() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", TODAY.plusMonths(1));
        jdbc.update("update kb_items set evidence_level = 'Low'");
        read("KB-0001").andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fiche fictive KB-0001"))
                .andExpect(jsonPath("$.contentText").value("Texte fictif"))
                .andExpect(jsonPath("$.sourceReference").value("Source fictive"))
                .andExpect(jsonPath("$.reviewDate").value(TODAY.minusYears(1).toString()))
                .andExpect(jsonPath("$.expiryDate").value(TODAY.plusMonths(1).toString()))
                .andExpect(jsonPath("$.evidenceLevel").value("Low"))
                .andExpect(jsonPath("$.fictional").value(true));
    }

    @Test
    void approvedSheetWithoutExpiryDateIsReadable() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", null);
        read("KB-0001").andExpect(status().isOk()).andExpect(jsonPath("$.expiryDate").isEmpty());
    }

    @Test
    void hiddenAndUnknownSheetsGiveTheSameAnswer() throws Exception {
        add("KB-0002", "TMP-A", "French", "Draft", TODAY.plusMonths(1));
        add("KB-0003", "TMP-A", "French", "Retired", TODAY.plusMonths(1));
        add("KB-0004", "TMP-A", "French", "Clinically approved", TODAY.minusDays(1));
        for (String contentId : new String[] {"KB-0002", "KB-0003", "KB-0004", "KB-9999"}) {
            read(contentId).andExpect(status().isNotFound());
        }
    }

    @Test
    void readingASheetNeedsAToken() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", null);
        mvc.perform(get("/api/library/sheets/KB-0001")).andExpect(status().isUnauthorized());
    }

    private ResultActions search(String query) throws Exception {
        return mvc.perform(get("/api/library/sheets").param("q", query).with(jwt()));
    }

    private void addText(String id, String title, String text) {
        add(id, "TMP-A", "French", "Clinically approved", null);
        jdbc.update("update kb_items set title = ?, content_text = ? where content_id = ?", title, text, id);
    }

    @Test
    void searchLooksForEveryWordInTitleAndText() throws Exception {
        addText("KB-0001", "Mot rouge", "Un texte fictif sur la colère");
        addText("KB-0002", "Mot bleu", "Un autre texte fictif");
        search("mot").andExpect(jsonPath("$[*].contentId", contains("KB-0001", "KB-0002")));
        search("ROUGE colere").andExpect(jsonPath("$[*].contentId", contains("KB-0001")));
        search("bleu colere").andExpect(jsonPath("$", empty()));
        search("  ").andExpect(jsonPath("$.length()").value(2));
        search("%").andExpect(jsonPath("$", empty()));
    }

    @Test
    void searchIgnoresArabicVowelsAndLetterVariants() throws Exception {
        addText("KB-0001", "الخُصوبة", "نص وهمي");
        search("الخصوبه").andExpect(jsonPath("$[*].contentId", contains("KB-0001")));
    }

    @Test
    void searchNeverShowsHiddenSheetsAndCombinesWithFilters() throws Exception {
        add("KB-0001", "TMP-A", "French", "Clinically approved", null);
        add("KB-0002", "TMP-A", "French", "Draft", null);
        add("KB-0003", "TMP-A", "French", "Retired", null);
        add("KB-0004", "TMP-A", "French", "Clinically approved", TODAY.minusDays(1));
        add("KB-0005", "TMP-B", "French", "Clinically approved", null);
        search("fictive").andExpect(jsonPath("$[*].contentId", contains("KB-0001", "KB-0005")));
        list("?topic=TMP-B&language=French&q=fictive").andExpect(jsonPath("$[*].contentId", contains("KB-0005")));
    }

    @Test
    void tooLongSearchIsRefused() throws Exception {
        search("a".repeat(101)).andExpect(status().isBadRequest());
    }
}
