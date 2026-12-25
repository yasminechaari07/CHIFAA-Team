package tn.chifaa.api.user;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.chifaa.api.config.ChifaaProperties;
import tn.chifaa.api.config.IdentityCrypto;
import tn.chifaa.api.config.SqliteTimestamps;
import tn.chifaa.api.error.ApiException;
import tn.chifaa.api.security.CurrentUser;

/**
 * M2 (profil) et M7 (mes données).
 *
 * <p>Toutes ces routes agissent sur la personne du jeton : aucune ne prend un
 * user_pid en paramètre, donc personne ne peut viser le compte d'une autre.</p>
 */
@Tag(name = "M2 / M7 - Profil et mes données")
@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final JdbcClient db;
    private final ChifaaProperties properties;
    private final JsonMapper json;
    private final IdentityCrypto identityCrypto;

    public MeController(JdbcClient db, ChifaaProperties properties, JsonMapper json, IdentityCrypto identityCrypto) {
        this.db = db;
        this.properties = properties;
        this.json = json;
        this.identityCrypto = identityCrypto;
    }

    public record Profile(String ageBand, String governorate, String preferredLanguage,
                          String accessChannel, LocalDate registrationDate, LocalDate lastActiveDate) {
    }

    @Operation(summary = "Mon profil (tranche d'âge, gouvernorat, langue)")
    @GetMapping("/profile")
    public Profile profile() {
        return db.sql("""
                        SELECT age_band, governorate, preferred_language, access_channel,
                               registration_date, last_active_date
                        FROM users WHERE user_pid = :pid""")
                .param("pid", CurrentUser.userPid().toString())
                .query(Profile.class).optional()
                .orElseThrow(() -> ApiException.notFound("Compte"));
    }

    public record ProfileUpdate(@NotBlank String ageBand, @NotBlank String governorate,
                                @NotBlank String preferredLanguage) {
    }

    @Operation(summary = "Modifie mon profil ; les listes sont vérifiées par la base")
    @PutMapping("/profile")
    public Profile updateProfile(@Valid @RequestBody ProfileUpdate update) {
        int rows = db.sql("""
                        UPDATE users SET age_band = :age, governorate = :gov,
                                         preferred_language = :lang, last_active_date = CURRENT_DATE
                        WHERE user_pid = :pid""")
                .param("age", update.ageBand())
                .param("gov", update.governorate())
                .param("lang", update.preferredLanguage())
                .param("pid", CurrentUser.userPid().toString())
                .update();
        if (rows == 0) {
            throw ApiException.notFound("Compte");
        }
        return profile();
    }

    public record Consent(String consentId, String purpose, String version, String status,
                          OffsetDateTime givenAt, OffsetDateTime withdrawnAt, String captureMethod) {
    }

    @Operation(summary = "Mes consentements, du plus récent au plus ancien")
    @GetMapping("/consents")
    public List<Consent> consents() {
        return db.sql("""
                        SELECT consent_id, consent_purpose AS purpose, consent_version AS version,
                               consent_status AS status, given_at, withdrawn_at, capture_method
                        FROM consents WHERE user_pid = :pid ORDER BY given_at DESC, consent_id DESC""")
                .param("pid", CurrentUser.userPid().toString())
                .query((rs, rowNum) -> new Consent(rs.getString("consent_id"), rs.getString("purpose"),
                        rs.getString("version"), rs.getString("status"),
                        SqliteTimestamps.parse(rs.getString("given_at")),
                        SqliteTimestamps.parse(rs.getString("withdrawn_at")),
                        rs.getString("capture_method"))).list();
    }

    @Operation(summary = "Donne un consentement (service, health ou survey)")
    @PostMapping("/consents/{purpose}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void give(@PathVariable String purpose) {
        UUID pid = CurrentUser.userPid();
        String value = ConsentPurpose.fromPath(purpose).dbValue;
        db.sql("UPDATE consents SET consent_status = 'Expired' WHERE user_pid = :pid AND consent_purpose = :purpose AND consent_status = 'Given' AND consent_version <> :version")
                .param("pid", pid.toString()).param("purpose", value)
                .param("version", properties.consentVersion()).update();
        boolean active = db.sql("SELECT EXISTS(SELECT 1 FROM consents WHERE user_pid = :pid AND consent_purpose = :purpose AND consent_status = 'Given')")
                .param("pid", pid.toString()).param("purpose", value).query(Boolean.class).single();
        if (!active) {
            int next = db.sql("SELECT coalesce(max(CAST(substr(consent_id, 4) AS INTEGER)), 0) + 1 FROM consents")
                    .query(Integer.class).single();
            db.sql("INSERT INTO consents (consent_id, user_pid, consent_purpose, consent_version, consent_status, capture_method) VALUES (:id, :pid, :purpose, :version, 'Given', 'In-app')")
                    .param("id", "CS-%05d".formatted(next)).param("pid", pid.toString())
                    .param("purpose", value).param("version", properties.consentVersion()).update();
        }
    }

    @Operation(summary = "Retire un consentement ; l'historique est conservé")
    @DeleteMapping("/consents/{purpose}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@PathVariable String purpose) {
        db.sql("UPDATE consents SET consent_status = 'Withdrawn', withdrawn_at = CURRENT_TIMESTAMP WHERE user_pid = :pid AND consent_purpose = :purpose AND consent_status = 'Given'")
                .param("pid", CurrentUser.userPid().toString())
                .param("purpose", ConsentPurpose.fromPath(purpose).dbValue).update();
    }

    @Operation(summary = "Exporte toutes mes données en JSON",
            description = "Les données de santé ne sont incluses que si le consentement santé est donné.")
    @GetMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> export() {
        UUID pid = CurrentUser.userPid();
        Map<String, Object> document = new LinkedHashMap<>();
        db.sql("SELECT phone_number_enc, display_name_enc FROM identities WHERE user_pid = :pid")
                .param("pid", pid.toString()).query((rs, row) -> {
                    Map<String, Object> identity = new LinkedHashMap<>();
                    identity.put("phone_number", identityCrypto.decrypt(rs.getBytes("phone_number_enc")));
                    identity.put("display_name", identityCrypto.decrypt(rs.getBytes("display_name_enc")));
                    document.put("identity", identity);
                    return identity;
                }).optional();
        document.put("profile", rows("SELECT age_band, governorate, preferred_language, access_channel, registration_date, last_active_date FROM users WHERE user_pid = :pid", pid));
        document.put("consents", rows("SELECT consent_id, consent_purpose, consent_version, consent_status, given_at, withdrawn_at, capture_method FROM consents WHERE user_pid = :pid ORDER BY given_at", pid));
        document.put("chat_sessions", rows("SELECT session_id, channel, started_at, ended_at FROM chat_sessions WHERE user_pid = :pid", pid));
        document.put("messages", rows("SELECT m.message_id, m.session_id, m.sender_role, m.message_timestamp, m.message_text, m.detected_language, m.topic_tag, m.distress_flag, m.user_feedback FROM messages m JOIN chat_sessions s ON s.session_id = m.session_id WHERE s.user_pid = :pid ORDER BY m.message_timestamp", pid));
        document.put("data_requests", rows("SELECT request_id, record_type, received_at, closed_at, outcome, inpdp_notified FROM data_requests WHERE user_pid = :pid", pid));
        boolean healthConsent = db.sql("SELECT EXISTS(SELECT 1 FROM consents WHERE user_pid = :pid AND consent_purpose = 'Health data' AND consent_status = 'Given')")
                .param("pid", pid.toString()).query(Boolean.class).single();
        if (healthConsent) {
            Map<String, Object> health = new LinkedHashMap<>();
            health.put("profile", rows("SELECT * FROM health_profiles WHERE user_pid = :pid", pid));
            health.put("treatments", rows("SELECT treatment_type FROM health_profile_treatments WHERE user_pid = :pid", pid));
            health.put("checkins", rows("SELECT c.checkin_id, c.checkin_date, e.side_effect FROM health_checkins c LEFT JOIN checkin_side_effects e ON e.checkin_id = c.checkin_id WHERE c.user_pid = :pid ORDER BY c.checkin_date DESC", pid));
            document.put("health", health);
        }
        String body;
        try { body = json.writeValueAsString(document); }
        catch (JacksonException e) { throw new IllegalStateException("Export JSON failed", e); }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"chifaa-mes-donnees.json\"")
                .body(body);
    }

    private List<Map<String, Object>> rows(String sql, UUID pid) {
        return db.sql(sql).param("pid", pid.toString()).query((rs, row) -> {
            Map<String, Object> values = new LinkedHashMap<>();
            var metadata = rs.getMetaData();
            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                values.put(metadata.getColumnLabel(i), rs.getObject(i));
            }
            return values;
        }).list();
    }

    public record DeletionRequest(String requestId, LocalDate receivedAt) {
    }

    @Operation(summary = "Demande la suppression de mon compte",
            description = "La demande est traitée dans le back-office par le responsable des données.")
    @PostMapping("/deletion-request")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Transactional
    public DeletionRequest requestDeletion() {
        UUID pid = CurrentUser.userPid();
        // Une seule demande ouverte à la fois : un deuxième appui renvoie la même.
        return db.sql("""
                        SELECT request_id, received_at FROM data_requests
                        WHERE user_pid = :pid AND record_type = 'Deletion request' AND closed_at IS NULL""")
                .param("pid", pid.toString())
                .query(DeletionRequest.class).optional()
                .orElseGet(() -> db.sql("""
                        INSERT INTO data_requests (request_id, user_pid, record_type)
                        VALUES (:id, :pid, 'Deletion request')
                                RETURNING request_id, received_at""")
                        .param("id", nextRequestId()).param("pid", pid.toString())
                        .query(DeletionRequest.class).single());
    }

    private String nextRequestId() {
        int next = db.sql("SELECT coalesce(max(CAST(substr(request_id, 5) AS INTEGER)), 0) + 1 FROM data_requests")
                .query(Integer.class).single();
        if (next > 999) throw new IllegalStateException("Limite de demandes atteinte");
        return "REQ-%03d".formatted(next);
    }
}
