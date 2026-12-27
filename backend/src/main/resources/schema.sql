-- CHIFAA : script SQL pour SQLite (21 tables), d'après la section 5.1 du sujet
-- Chaque instruction se termine par ;;  (spring.sql.init.separator=;;)
-- UUID, dates et heures : TEXT (ISO 8601, UTC). Booléens : INTEGER 0/1.
-- TODO : listes à compléter avec le catalogue (AT-007, AT-022, AT-044, AT-073)

CREATE TABLE IF NOT EXISTS users (
    user_pid             TEXT NOT NULL PRIMARY KEY,
    age_band             TEXT NOT NULL CHECK (age_band IN ('18–29','30–39','40–49','50–59','60+')),
    governorate          TEXT NOT NULL CHECK (governorate LIKE 'TN-__'),
    preferred_language   TEXT NOT NULL CHECK (preferred_language IN ('Darija','French','MSA','Mixed')),
    access_channel       TEXT CHECK (access_channel IN ('App','Web','WhatsApp','Voice')),
    age_confirmed_18plus INTEGER NOT NULL CHECK (age_confirmed_18plus = 1),
    registration_date    TEXT NOT NULL DEFAULT (date('now')),
    last_active_date     TEXT CHECK (last_active_date >= registration_date)
);;

CREATE TABLE IF NOT EXISTS staff (
    staff_id      TEXT NOT NULL PRIMARY KEY CHECK (staff_id GLOB '[A-Z][A-Z]-[0-9][0-9]'),
    login         TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role          TEXT NOT NULL CHECK (role IN ('Data steward','Clinical reviewer','Safety reviewer','Content team','Admin')),
    mfa_enabled   INTEGER NOT NULL DEFAULT 1 CHECK (mfa_enabled IN (0,1)),
    active        INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1)),
    created_at    TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ','now'))
);;

CREATE TABLE IF NOT EXISTS organisations (
    org_id        TEXT NOT NULL PRIMARY KEY CHECK (org_id GLOB 'ORG-[0-9][0-9][0-9]'),
    org_name      TEXT NOT NULL,
    -- 9 types de M6 ; codes exacts à confirmer avec AT-032
    service_type  TEXT NOT NULL CHECK (service_type IN ('oncologie','psychologique','juridique','fertilité','financier','pairs','prothèses et perruques','transport','aide CNAM')),
    governorate   TEXT NOT NULL CHECK (governorate LIKE 'TN-__'),
    contact_phone TEXT,
    address       TEXT,
    cost          TEXT CHECK (cost IN ('Free','Covered by CNAM','Paid','Unknown')),
    verified_date TEXT NOT NULL,
    verification_method TEXT CHECK (verification_method IN ('Phone call','Site visit','Partner confirmation'))
);;

CREATE TABLE IF NOT EXISTS game_modules (
    module_id TEXT NOT NULL PRIMARY KEY CHECK (module_id GLOB 'GM-[0-9][0-9]'),
    title     TEXT NOT NULL,
    topic     TEXT NOT NULL,
    active    INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0,1))
);;

CREATE TABLE IF NOT EXISTS kb_items (
    content_id          TEXT NOT NULL PRIMARY KEY CHECK (content_id GLOB 'KB-[0-9][0-9][0-9][0-9]'),
    clinical_reviewer   TEXT REFERENCES staff(staff_id) ON DELETE RESTRICT,
    superseded_by       TEXT REFERENCES kb_items(content_id) ON DELETE SET NULL,
    title               TEXT NOT NULL,
    topic               TEXT NOT NULL,
    content_text        TEXT NOT NULL,
    language            TEXT NOT NULL CHECK (language IN ('Darija','French','MSA')),
    source_type         TEXT NOT NULL,  -- TODO AT-044 : 5 valeurs
    source_reference    TEXT NOT NULL,
    evidence_level      TEXT CHECK (evidence_level IN ('High','Moderate','Low','Expert opinion')),
    local_applicability TEXT CHECK (local_applicability IN ('Applies','Needs adaptation','Not applicable')),
    content_version     TEXT NOT NULL CHECK (content_version GLOB 'v[0-9]*.[0-9]*'),
    approval_status     TEXT NOT NULL DEFAULT 'Draft' CHECK (approval_status IN ('Draft','Clinically approved','Retired')),
    review_date         TEXT,
    expiry_date         TEXT,
    is_fictional        INTEGER NOT NULL DEFAULT 1 CHECK (is_fictional IN (0,1)),
    CHECK (approval_status <> 'Clinically approved' OR review_date IS NOT NULL),
    CHECK (expiry_date > review_date)
);;

CREATE TABLE IF NOT EXISTS identities (
    identity_record_id TEXT NOT NULL PRIMARY KEY,
    user_pid           TEXT NOT NULL UNIQUE REFERENCES users(user_pid) ON DELETE CASCADE,
    phone_number_enc   BLOB NOT NULL,
    phone_hash         TEXT NOT NULL UNIQUE CHECK (length(phone_hash) = 64),
    display_name_enc   BLOB,
    created_at         TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ','now'))
);;

CREATE TABLE IF NOT EXISTS consents (
    consent_id      TEXT NOT NULL PRIMARY KEY CHECK (consent_id GLOB 'CS-[0-9][0-9][0-9][0-9][0-9]'),
    user_pid        TEXT REFERENCES users(user_pid) ON DELETE SET NULL,
    consent_purpose TEXT NOT NULL CHECK (consent_purpose IN ('Service use','Health data','AI training reuse','Research interview','Survey','Usability test','Recording')),
    consent_version TEXT NOT NULL CHECK (consent_version GLOB 'v[0-9]*.[0-9]*'),
    consent_status  TEXT NOT NULL CHECK (consent_status IN ('Given','Withdrawn','Expired')),
    given_at        TEXT NOT NULL,
    withdrawn_at    TEXT CHECK (withdrawn_at >= given_at),
    capture_method  TEXT NOT NULL CHECK (capture_method IN ('In-app','Written form','Recorded verbal')),
    CHECK (consent_status <> 'Withdrawn' OR withdrawn_at IS NOT NULL)
);;

CREATE TABLE IF NOT EXISTS health_profiles (
    user_pid               TEXT NOT NULL PRIMARY KEY REFERENCES users(user_pid) ON DELETE CASCADE,
    cancer_type            TEXT CHECK (cancer_type IN ('Breast','Cervical','Other','Prefer not to say')),
    care_phase             TEXT,  -- TODO AT-007 : 7 étapes
    diagnosis_period_band  TEXT CHECK (diagnosis_period_band IN ('<1 yr','1–2 yrs','3–5 yrs','>5 yrs')),
    diagnosis_year         INTEGER CHECK (diagnosis_year >= 1950),  -- borne haute : à vérifier dans l'API
    facility_type          TEXT CHECK (facility_type IN ('Public hospital','Private clinic','Abroad','Prefer not to say')),
    fertility_info_interest INTEGER CHECK (fertility_info_interest IN (0,1)),
    health_consent_version TEXT NOT NULL,
    updated_at             TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ','now'))
);;

CREATE TABLE IF NOT EXISTS health_profile_treatments (
    user_pid       TEXT NOT NULL REFERENCES health_profiles(user_pid) ON DELETE CASCADE,
    treatment_type TEXT NOT NULL CHECK (treatment_type IN ('Surgery','Reconstruction','Chemotherapy','Radiotherapy','Hormone therapy','Targeted therapy','Immunotherapy','Prefer not to say')),
    PRIMARY KEY (user_pid, treatment_type)
);;

CREATE TABLE IF NOT EXISTS health_checkins (
    checkin_id   TEXT NOT NULL PRIMARY KEY,
    user_pid     TEXT NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    checkin_date TEXT NOT NULL
);;

CREATE TABLE IF NOT EXISTS checkin_side_effects (
    checkin_id  TEXT NOT NULL REFERENCES health_checkins(checkin_id) ON DELETE CASCADE,
    side_effect TEXT NOT NULL,  -- TODO AT-073 : 11 valeurs
    PRIMARY KEY (checkin_id, side_effect)
);;

CREATE TABLE IF NOT EXISTS chat_sessions (
    session_id TEXT NOT NULL PRIMARY KEY,
    user_pid   TEXT NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    channel    TEXT NOT NULL CHECK (channel IN ('App','Web','WhatsApp','Voice')),
    started_at TEXT NOT NULL,
    ended_at   TEXT CHECK (ended_at >= started_at)
);;

CREATE TABLE IF NOT EXISTS messages (
    message_id          TEXT NOT NULL PRIMARY KEY,
    session_id          TEXT NOT NULL REFERENCES chat_sessions(session_id) ON DELETE CASCADE,
    content_id          TEXT REFERENCES kb_items(content_id) ON DELETE SET NULL,
    sender_role         TEXT NOT NULL CHECK (sender_role IN ('User','AI','Human reviewer')),
    message_timestamp   TEXT NOT NULL,
    message_text        TEXT NOT NULL,
    detected_language   TEXT CHECK (detected_language IN ('Darija','French','MSA','Mixed')),
    topic_tag           TEXT,
    distress_flag       INTEGER NOT NULL DEFAULT 0 CHECK (distress_flag IN (0,1)),
    rephrase_flag       INTEGER NOT NULL DEFAULT 0 CHECK (rephrase_flag IN (0,1)),
    error_flag          INTEGER NOT NULL DEFAULT 0 CHECK (error_flag IN (0,1)),
    response_latency_ms INTEGER CHECK (response_latency_ms >= 0),
    kb_version          TEXT CHECK (kb_version GLOB 'KB-[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'),
    user_feedback       INTEGER CHECK (user_feedback BETWEEN 1 AND 5)
);;

CREATE TABLE IF NOT EXISTS safety_events (
    event_id         TEXT NOT NULL PRIMARY KEY,
    user_pid         TEXT REFERENCES users(user_pid) ON DELETE SET NULL,
    session_id       TEXT REFERENCES chat_sessions(session_id) ON DELETE SET NULL,
    reviewer_id      TEXT REFERENCES staff(staff_id) ON DELETE RESTRICT,
    org_id           TEXT REFERENCES organisations(org_id) ON DELETE SET NULL,
    trigger_type     TEXT NOT NULL,  -- TODO AT-022 : 7 valeurs
    severity         TEXT NOT NULL CHECK (severity IN ('Low','Medium','High','Critical')),
    action_taken     TEXT CHECK (action_taken IN ('Resource shared','Human contacted','Referral','None needed')),
    event_status     TEXT NOT NULL DEFAULT 'Open' CHECK (event_status IN ('Open','In progress','Resolved','Closed')),
    flagged_at       TEXT NOT NULL,
    resolved_at      TEXT CHECK (resolved_at >= flagged_at),
    referral_outcome TEXT CHECK (referral_outcome IN ('Contacted','Attended','Declined','Unknown','N/A'))
);;

CREATE TABLE IF NOT EXISTS organisation_languages (
    org_id   TEXT NOT NULL REFERENCES organisations(org_id) ON DELETE CASCADE,
    language TEXT NOT NULL CHECK (language IN ('Darija','French','MSA')),
    PRIMARY KEY (org_id, language)
);;

CREATE TABLE IF NOT EXISTS game_attempts (
    attempt_id        TEXT NOT NULL PRIMARY KEY,
    user_pid          TEXT NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    module_id         TEXT NOT NULL REFERENCES game_modules(module_id) ON DELETE RESTRICT,
    attempt_number    INTEGER NOT NULL CHECK (attempt_number >= 1),
    pre_score         INTEGER CHECK (pre_score BETWEEN 0 AND 100),
    quiz_score        INTEGER CHECK (quiz_score BETWEEN 0 AND 100),
    completion_status TEXT NOT NULL CHECK (completion_status IN ('Started','Completed')),
    completed_at      TEXT,
    UNIQUE (user_pid, module_id, attempt_number),
    CHECK (completion_status <> 'Completed' OR completed_at IS NOT NULL)
);;

CREATE TABLE IF NOT EXISTS survey_responses (
    response_id               TEXT NOT NULL PRIMARY KEY,
    user_pid                  TEXT NOT NULL REFERENCES users(user_pid) ON DELETE CASCADE,
    consent_id                TEXT NOT NULL REFERENCES consents(consent_id) ON DELETE RESTRICT,
    survey_wave               TEXT NOT NULL CHECK (survey_wave GLOB 'W[0-9]*'),
    survey_date               TEXT NOT NULL,
    time_since_diagnosis_band TEXT CHECK (time_since_diagnosis_band IN ('<1 yr','1–2 yrs','3–5 yrs','>5 yrs')),
    quality_of_life_score     NUMERIC,
    chifaa_satisfaction       INTEGER CHECK (chifaa_satisfaction BETWEEN 1 AND 5),
    open_comments             TEXT
);;

CREATE TABLE IF NOT EXISTS survey_unmet_needs (
    response_id TEXT NOT NULL REFERENCES survey_responses(response_id) ON DELETE CASCADE,
    need        TEXT NOT NULL CHECK (need IN ('Information','Emotional','Financial','Legal','Fertility','Practical','Other')),
    PRIMARY KEY (response_id, need)
);;

CREATE TABLE IF NOT EXISTS survey_support_sources (
    response_id TEXT NOT NULL REFERENCES survey_responses(response_id) ON DELETE CASCADE,
    source      TEXT NOT NULL CHECK (source IN ('Family','Peers','Association','Clinician','Online','CHIFAA')),
    PRIMARY KEY (response_id, source)
);;

CREATE TABLE IF NOT EXISTS data_requests (
    request_id     TEXT NOT NULL PRIMARY KEY CHECK (request_id GLOB 'REQ-[0-9][0-9][0-9]'),
    user_pid       TEXT REFERENCES users(user_pid) ON DELETE SET NULL,
    handled_by     TEXT REFERENCES staff(staff_id) ON DELETE RESTRICT,
    record_type    TEXT NOT NULL CHECK (record_type IN ('Access request','Rectification','Deletion request','Consent withdrawal','Incident / breach')),
    -- Base créée avant cette colonne : ajoutée au démarrage par config/DataRequestStatusMigration.java
    status         TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','IN_PROGRESS','CLOSED')),
    received_at    TEXT NOT NULL,
    closed_at      TEXT CHECK (closed_at >= received_at),
    outcome        TEXT,
    inpdp_notified INTEGER NOT NULL DEFAULT 0 CHECK (inpdp_notified IN (0,1))
);;

CREATE TABLE IF NOT EXISTS access_log (
    log_id      TEXT NOT NULL PRIMARY KEY,
    staff_id    TEXT NOT NULL REFERENCES staff(staff_id) ON DELETE RESTRICT,
    table_name  TEXT NOT NULL,
    record_ref  TEXT NOT NULL,
    action      TEXT NOT NULL CHECK (action IN ('Read','Export','Edit','Delete')),
    purpose     TEXT NOT NULL CHECK (purpose IN ('Safety follow-up','Support','Analysis','Maintenance','Audit','Other')),
    accessed_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ','now'))
);;

-- access_log en ajout seul
CREATE TRIGGER IF NOT EXISTS access_log_no_update BEFORE UPDATE ON access_log
BEGIN SELECT RAISE(ABORT, 'access_log : ajout seul'); END;;

CREATE TRIGGER IF NOT EXISTS access_log_no_delete BEFORE DELETE ON access_log
BEGIN SELECT RAISE(ABORT, 'access_log : ajout seul'); END;;