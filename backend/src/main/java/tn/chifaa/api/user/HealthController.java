package tn.chifaa.api.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.chifaa.api.error.ApiException;
import tn.chifaa.api.security.CurrentUser;

@Tag(name = "M3 - Espace santé")
@RestController
@RequestMapping("/api/v1/me/health")
public class HealthController {
    private final JdbcClient db;

    public HealthController(JdbcClient db) { this.db = db; }

    public record HealthProfile(String cancerType, String carePhase, String diagnosisPeriodBand,
            @Min(1950) @Max(2100) Integer diagnosisYear, String facilityType,
            Boolean fertilityInfoInterest, @Size(max = 10) List<String> treatmentTypes,
            String healthConsentVersion, OffsetDateTime updatedAt) {}

    @Operation(summary = "Mon parcours de soins (consentement santé requis)")
    @GetMapping("/profile")
    public HealthProfile profile() {
        String pid = CurrentUser.userPid().toString();
        requireHealthConsent(pid);
        HealthProfile stored = db.sql("SELECT * FROM health_profiles WHERE user_pid = :pid").param("pid", pid)
                .query((rs, n) -> new HealthProfile(rs.getString("cancer_type"), rs.getString("care_phase"),
                        rs.getString("diagnosis_period_band"), nullableInt(rs, "diagnosis_year"),
                        rs.getString("facility_type"), nullableBoolean(rs, "fertility_info_interest"), List.of(),
                        rs.getString("health_consent_version"), timestamp(rs.getString("updated_at"))))
                .optional().orElseThrow(() -> ApiException.notFound("Parcours de soins"));
        List<String> treatments = db.sql("SELECT treatment_type FROM health_profile_treatments WHERE user_pid = :pid ORDER BY treatment_type")
                .param("pid", pid).query(String.class).list();
        return new HealthProfile(stored.cancerType(), stored.carePhase(), stored.diagnosisPeriodBand(),
                stored.diagnosisYear(), stored.facilityType(), stored.fertilityInfoInterest(), treatments,
                stored.healthConsentVersion(), stored.updatedAt());
    }

    @PutMapping("/profile")
    @Transactional
    public HealthProfile saveProfile(@Valid @RequestBody HealthProfile p) {
        String pid = CurrentUser.userPid().toString();
        requireHealthConsent(pid);
        db.sql("""
                INSERT INTO health_profiles (user_pid, cancer_type, care_phase, diagnosis_period_band,
                    diagnosis_year, facility_type, fertility_info_interest, health_consent_version)
                VALUES (:pid, :cancer, :phase, :period, :year, :facility, :fertility, :version)
                ON CONFLICT(user_pid) DO UPDATE SET cancer_type=excluded.cancer_type,
                    care_phase=excluded.care_phase, diagnosis_period_band=excluded.diagnosis_period_band,
                    diagnosis_year=excluded.diagnosis_year, facility_type=excluded.facility_type,
                    fertility_info_interest=excluded.fertility_info_interest,
                    health_consent_version=excluded.health_consent_version, updated_at=CURRENT_TIMESTAMP""")
                .param("pid", pid).param("cancer", p.cancerType()).param("phase", p.carePhase())
                .param("period", p.diagnosisPeriodBand()).param("year", p.diagnosisYear())
                .param("facility", p.facilityType()).param("fertility", p.fertilityInfoInterest())
                .param("version", activeHealthVersion(pid)).update();
        db.sql("DELETE FROM health_profile_treatments WHERE user_pid = :pid").param("pid", pid).update();
        if (p.treatmentTypes() != null) for (String treatment : p.treatmentTypes().stream().distinct().toList()) {
            db.sql("INSERT INTO health_profile_treatments (user_pid, treatment_type) VALUES (:pid, :type)")
                    .param("pid", pid).param("type", treatment).update();
        }
        return profile();
    }

    public record Checkin(UUID checkinId, LocalDate checkinDate, List<String> sideEffects) {}

    @GetMapping("/checkins")
    public List<Checkin> checkins() {
        String pid = CurrentUser.userPid().toString();
        requireHealthConsent(pid);
        return db.sql("""
                SELECT c.checkin_id, c.checkin_date, group_concat(e.side_effect, '|') AS effects
                FROM health_checkins c LEFT JOIN checkin_side_effects e ON e.checkin_id=c.checkin_id
                WHERE c.user_pid=:pid GROUP BY c.checkin_id, c.checkin_date ORDER BY c.checkin_date DESC""")
                .param("pid", pid).query((rs, n) -> new Checkin(UUID.fromString(rs.getString("checkin_id")),
                        LocalDate.parse(rs.getString("checkin_date")), split(rs.getString("effects")))).list();
    }

    public record NewCheckin(@NotNull @PastOrPresent LocalDate checkinDate,
                             @NotNull @Size(max = 11) List<String> sideEffects) {}

    @PostMapping("/checkins")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Checkin addCheckin(@Valid @RequestBody NewCheckin c) {
        String pid = CurrentUser.userPid().toString();
        requireHealthConsent(pid);
        UUID id = UUID.randomUUID();
        db.sql("INSERT INTO health_checkins (checkin_id, user_pid, checkin_date) VALUES (:id, :pid, :date)")
                .param("id", id.toString()).param("pid", pid).param("date", c.checkinDate().toString()).update();
        for (String effect : c.sideEffects().stream().distinct().toList()) {
            db.sql("INSERT INTO checkin_side_effects (checkin_id, side_effect) VALUES (:id, :effect)")
                    .param("id", id.toString()).param("effect", effect).update();
        }
        return new Checkin(id, c.checkinDate(), c.sideEffects().stream().distinct().sorted().toList());
    }

    private void requireHealthConsent(String pid) {
        boolean allowed = db.sql("SELECT EXISTS(SELECT 1 FROM consents WHERE user_pid=:pid AND consent_purpose='Health data' AND consent_status='Given')")
                .param("pid", pid).query(Boolean.class).single();
        if (!allowed) throw ApiException.forbidden("Le consentement aux données de santé est requis");
    }

    private String activeHealthVersion(String pid) {
        return db.sql("SELECT consent_version FROM consents WHERE user_pid=:pid AND consent_purpose='Health data' AND consent_status='Given' ORDER BY given_at DESC LIMIT 1")
                .param("pid", pid).query(String.class).single();
    }

    private static List<String> split(String value) { return value == null || value.isBlank() ? List.of() : List.of(value.split("\\|")); }
    private static Integer nullableInt(ResultSet rs, String key) throws SQLException { int value = rs.getInt(key); return rs.wasNull() ? null : value; }
    private static Boolean nullableBoolean(ResultSet rs, String key) throws SQLException { Object value = rs.getObject(key); return value == null ? null : ((Number) value).intValue() != 0; }
    private static OffsetDateTime timestamp(String value) {
        if (value == null) return null;
        String normalized = value.replace(' ', 'T');
        return normalized.endsWith("Z") || normalized.contains("+")
                ? OffsetDateTime.parse(normalized) : LocalDateTime.parse(normalized).atOffset(ZoneOffset.UTC);
    }
}
