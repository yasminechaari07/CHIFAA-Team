CREATE TABLE IF NOT EXISTS users (
    user_pid            TEXT PRIMARY KEY ,
    age_band            VARCHAR(10) NOT NULL
        CHECK (age_band IN ('18–29','30–39','40–49','50–59','60+')),
    governorate         CHAR(5) NOT NULL
        CHECK (governorate IN (
          'TN-11','TN-12','TN-13','TN-14','TN-21','TN-22','TN-23','TN-31',
          'TN-32','TN-33','TN-34','TN-41','TN-42','TN-43','TN-51','TN-52',
          'TN-53','TN-61','TN-71','TN-72','TN-73','TN-81','TN-82','TN-83')),
    preferred_language  VARCHAR(10) NOT NULL
        CHECK (preferred_language IN ('Darija','French','MSA','Mixed')),
    access_channel      VARCHAR(10)
        CHECK (access_channel IN ('App','Web','WhatsApp','Voice')),
    age_confirmed_18plus BOOLEAN NOT NULL CHECK (age_confirmed_18plus),
    registration_date   DATE NOT NULL DEFAULT CURRENT_DATE,
    last_active_date    DATE CHECK (last_active_date >= registration_date)
);

CREATE TABLE IF NOT EXISTS identities (
    identity_record_id  TEXT PRIMARY KEY ,
    user_pid            TEXT NOT NULL UNIQUE
        REFERENCES users (user_pid) ON DELETE CASCADE,
    phone_number_enc    BLOB NOT NULL,
    phone_hash          CHAR(64) NOT NULL UNIQUE,
    display_name_enc    BLOB,
    created_at          TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS consents (
    consent_id       VARCHAR(8) PRIMARY KEY,
    user_pid         TEXT REFERENCES users (user_pid) ON DELETE SET NULL,
    consent_purpose  VARCHAR(25) NOT NULL
        CHECK (consent_purpose IN ('Service use','Health data',
          'AI training reuse','Research interview','Survey',
          'Usability test','Recording')),
    consent_version  VARCHAR(10) NOT NULL,
    consent_status   VARCHAR(10) NOT NULL
        CHECK (consent_status IN ('Given','Withdrawn','Expired')),
    given_at         TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    withdrawn_at     TEXT CHECK (withdrawn_at >= given_at),
    capture_method   VARCHAR(20) NOT NULL
        CHECK (capture_method IN ('In-app','Written form','Recorded verbal')),
    CHECK (consent_status <> 'Withdrawn' OR withdrawn_at IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS consents_user_idx ON consents (user_pid, consent_purpose);




CREATE TABLE IF NOT EXISTS staff (
    staff_id       VARCHAR(10) PRIMARY KEY,
    login          VARCHAR(100) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    role           VARCHAR(20) NOT NULL
        CHECK (role IN ('Data steward','Clinical reviewer','Safety reviewer',
          'Content team','Admin')),
    mfa_enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    active         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS kb_items (
    content_id          VARCHAR(7) PRIMARY KEY,
    clinical_reviewer   VARCHAR(10) REFERENCES staff (staff_id) ON DELETE RESTRICT,
    superseded_by       VARCHAR(7) REFERENCES kb_items (content_id) ON DELETE SET NULL,
    title               VARCHAR(200) NOT NULL,
    topic               VARCHAR(50) NOT NULL,
    content_text        TEXT NOT NULL,
    language            VARCHAR(10) NOT NULL
        CHECK (language IN ('Darija','French','MSA')),

    source_type         VARCHAR(25) NOT NULL
        CHECK (source_type IN ('Guideline','Peer-reviewed','Institutional',
          'Expert review','Patient organisation')),
    source_reference    TEXT NOT NULL,
    evidence_level      VARCHAR(20)
        CHECK (evidence_level IN ('High','Moderate','Low','Expert opinion')),
    local_applicability VARCHAR(20)
        CHECK (local_applicability IN ('Applies','Needs adaptation','Not applicable')),
    content_version     VARCHAR(10) NOT NULL,
    approval_status     VARCHAR(20) NOT NULL DEFAULT 'Draft'
        CHECK (approval_status IN ('Draft','Clinically approved','Retired')),
    review_date         DATE,
    expiry_date         DATE CHECK (expiry_date > review_date),
    is_fictional        BOOLEAN NOT NULL DEFAULT TRUE,

    CHECK (approval_status <> 'Clinically approved'
           OR (review_date IS NOT NULL AND clinical_reviewer IS NOT NULL)),
    CHECK (superseded_by <> content_id)
);

CREATE TABLE IF NOT EXISTS organisations (
    org_id              VARCHAR(7) PRIMARY KEY,
    org_name            VARCHAR(200) NOT NULL,

    service_type        VARCHAR(30) NOT NULL
        CHECK (service_type IN ('Oncology','Psychological','Legal','Fertility',
          'Financial','Peer support','Prosthesis & wigs','Transport',
          'CNAM assistance')),
    governorate         CHAR(5) NOT NULL
        CHECK (governorate IN (
          'TN-11','TN-12','TN-13','TN-14','TN-21','TN-22','TN-23','TN-31',
          'TN-32','TN-33','TN-34','TN-41','TN-42','TN-43','TN-51','TN-52',
          'TN-53','TN-61','TN-71','TN-72','TN-73','TN-81','TN-82','TN-83')),
    contact_phone       VARCHAR(20),
    address             TEXT,
    cost                VARCHAR(20)
        CHECK (cost IN ('Free','Covered by CNAM','Paid','Unknown')),
    verified_date       DATE NOT NULL,
    verification_method VARCHAR(25)
        CHECK (verification_method IN ('Phone call','Site visit','Partner confirmation'))
);

CREATE TABLE IF NOT EXISTS organisation_languages (
    org_id    VARCHAR(7) REFERENCES organisations (org_id) ON DELETE CASCADE,
    language  VARCHAR(10) CHECK (language IN ('Darija','French','MSA')),
    PRIMARY KEY (org_id, language)
);




CREATE TABLE IF NOT EXISTS health_profiles (
    user_pid                TEXT PRIMARY KEY
        REFERENCES users (user_pid) ON DELETE CASCADE,
    cancer_type             VARCHAR(25)
        CHECK (cancer_type IN ('Breast','Cervical','Other','Prefer not to say')),

    care_phase              VARCHAR(30)
        CHECK (care_phase IN ('Awaiting diagnosis','Newly diagnosed',
          'In active treatment','Post-treatment follow-up','Recurrence',
          'Survivorship','Prefer not to say')),
    diagnosis_period_band   VARCHAR(10)
        CHECK (diagnosis_period_band IN ('<1 yr','1–2 yrs','3–5 yrs','>5 yrs')),


    diagnosis_year          SMALLINT CHECK (diagnosis_year >= 1950),
    facility_type           VARCHAR(20)
        CHECK (facility_type IN ('Public hospital','Private clinic','Abroad',
          'Prefer not to say')),
    fertility_info_interest BOOLEAN,
    health_consent_version  VARCHAR(10) NOT NULL,
    updated_at              TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS health_profile_treatments (
    user_pid        TEXT REFERENCES health_profiles (user_pid) ON DELETE CASCADE,
    treatment_type  VARCHAR(20)
        CHECK (treatment_type IN ('Surgery','Reconstruction','Chemotherapy',
          'Radiotherapy','Hormone therapy','Targeted therapy','Immunotherapy',
          'Prefer not to say')),
    PRIMARY KEY (user_pid, treatment_type)
);

CREATE TABLE IF NOT EXISTS health_checkins (
    checkin_id    TEXT PRIMARY KEY ,
    user_pid      TEXT NOT NULL REFERENCES users (user_pid) ON DELETE CASCADE,
    checkin_date  DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS checkin_side_effects (
    checkin_id   TEXT REFERENCES health_checkins (checkin_id) ON DELETE CASCADE,


    side_effect  VARCHAR(25)
        CHECK (side_effect IN ('Fatigue','Nausea','Pain','Hair loss','Lymphedema',
          'Neuropathy','Hot flashes','Sleep problems','Anxiety','Low mood','Other')),
    PRIMARY KEY (checkin_id, side_effect)
);




CREATE TABLE IF NOT EXISTS chat_sessions (
    session_id  TEXT PRIMARY KEY,
    user_pid    TEXT NOT NULL REFERENCES users (user_pid) ON DELETE CASCADE,
    channel     VARCHAR(10) NOT NULL
        CHECK (channel IN ('App','Web','WhatsApp','Voice')),
    started_at  TEXT NOT NULL,
    ended_at    TEXT CHECK (ended_at >= started_at)
);

CREATE TABLE IF NOT EXISTS messages (
    message_id          TEXT PRIMARY KEY,
    session_id          TEXT NOT NULL
        REFERENCES chat_sessions (session_id) ON DELETE CASCADE,
    content_id          VARCHAR(7) REFERENCES kb_items (content_id) ON DELETE SET NULL,
    sender_role         VARCHAR(15) NOT NULL
        CHECK (sender_role IN ('User','AI','Human reviewer')),
    message_timestamp   TEXT NOT NULL,
    message_text        TEXT NOT NULL,
    detected_language   VARCHAR(10)
        CHECK (detected_language IN ('Darija','French','MSA','Mixed')),
    topic_tag           VARCHAR(50),
    distress_flag       BOOLEAN NOT NULL DEFAULT FALSE,
    rephrase_flag       BOOLEAN NOT NULL DEFAULT FALSE,
    error_flag          BOOLEAN NOT NULL DEFAULT FALSE,
    response_latency_ms INTEGER CHECK (response_latency_ms >= 0),
    kb_version          VARCHAR(12),
    user_feedback       SMALLINT CHECK (user_feedback BETWEEN 1 AND 5)
);

CREATE TABLE IF NOT EXISTS safety_events (
    event_id          TEXT PRIMARY KEY,
    user_pid          TEXT REFERENCES users (user_pid) ON DELETE SET NULL,
    session_id        TEXT REFERENCES chat_sessions (session_id) ON DELETE SET NULL,
    reviewer_id       VARCHAR(10) REFERENCES staff (staff_id) ON DELETE RESTRICT,
    org_id            VARCHAR(7) REFERENCES organisations (org_id) ON DELETE SET NULL,

    trigger_type      VARCHAR(30) NOT NULL
        CHECK (trigger_type IN ('Keyword match','Self-harm mention',
          'Medical emergency','User request for human','Repeated distress',
          'Reviewer flag','Other')),
    severity          VARCHAR(10) NOT NULL
        CHECK (severity IN ('Low','Medium','High','Critical')),
    action_taken      VARCHAR(20)
        CHECK (action_taken IN ('Resource shared','Human contacted','Referral',
          'None needed')),
    event_status      VARCHAR(12) NOT NULL DEFAULT 'Open'
        CHECK (event_status IN ('Open','In progress','Resolved','Closed')),
    flagged_at        TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at       TEXT CHECK (resolved_at >= flagged_at),
    referral_outcome  VARCHAR(10)
        CHECK (referral_outcome IN ('Contacted','Attended','Declined','Unknown','N/A'))
);




CREATE TABLE IF NOT EXISTS game_modules (
    module_id  VARCHAR(5) PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    topic      VARCHAR(50) NOT NULL,
    active     BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS game_attempts (
    attempt_id         TEXT PRIMARY KEY,
    user_pid           TEXT NOT NULL REFERENCES users (user_pid) ON DELETE CASCADE,
    module_id          VARCHAR(5) NOT NULL
        REFERENCES game_modules (module_id) ON DELETE RESTRICT,
    attempt_number     SMALLINT NOT NULL CHECK (attempt_number >= 1),
    pre_score          SMALLINT CHECK (pre_score BETWEEN 0 AND 100),
    quiz_score         SMALLINT CHECK (quiz_score BETWEEN 0 AND 100),
    completion_status  VARCHAR(10) NOT NULL
        CHECK (completion_status IN ('Started','Completed')),
    completed_at       TEXT,
    UNIQUE (user_pid, module_id, attempt_number),
    CHECK (completion_status <> 'Completed' OR completed_at IS NOT NULL)
);

CREATE TABLE IF NOT EXISTS survey_responses (
    response_id               TEXT PRIMARY KEY,
    user_pid                  TEXT NOT NULL REFERENCES users (user_pid) ON DELETE CASCADE,
    consent_id                VARCHAR(8) NOT NULL
        REFERENCES consents (consent_id) ON DELETE RESTRICT,
    survey_wave               VARCHAR(5) NOT NULL,
    survey_date               DATE NOT NULL,
    time_since_diagnosis_band VARCHAR(10)
        CHECK (time_since_diagnosis_band IN ('<1 yr','1–2 yrs','3–5 yrs','>5 yrs')),
    quality_of_life_score     NUMERIC(5,2),
    chifaa_satisfaction       SMALLINT CHECK (chifaa_satisfaction BETWEEN 1 AND 5),
    open_comments             TEXT
);

CREATE TABLE IF NOT EXISTS survey_unmet_needs (
    response_id  TEXT REFERENCES survey_responses (response_id) ON DELETE CASCADE,
    need         VARCHAR(15)
        CHECK (need IN ('Information','Emotional','Financial','Legal','Fertility',
          'Practical','Other')),
    PRIMARY KEY (response_id, need)
);

CREATE TABLE IF NOT EXISTS survey_support_sources (
    response_id  TEXT REFERENCES survey_responses (response_id) ON DELETE CASCADE,
    source       VARCHAR(15)
        CHECK (source IN ('Family','Peers','Association','Clinician','Online','CHIFAA')),
    PRIMARY KEY (response_id, source)
);



CREATE TABLE IF NOT EXISTS data_requests (
    request_id      VARCHAR(7) PRIMARY KEY,
    user_pid        TEXT REFERENCES users (user_pid) ON DELETE SET NULL,
    handled_by      VARCHAR(10) REFERENCES staff (staff_id) ON DELETE RESTRICT,
    record_type     VARCHAR(25) NOT NULL
        CHECK (record_type IN ('Access request','Rectification','Deletion request',
          'Consent withdrawal','Incident / breach')),
    received_at     DATE NOT NULL DEFAULT CURRENT_DATE,
    closed_at       DATE CHECK (closed_at >= received_at),
    outcome         TEXT,
    inpdp_notified  BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS access_log (
    log_id       TEXT PRIMARY KEY ,
    staff_id     VARCHAR(10) NOT NULL REFERENCES staff (staff_id) ON DELETE RESTRICT,
    table_name   VARCHAR(50) NOT NULL,
    record_ref   VARCHAR(50) NOT NULL,
    action       VARCHAR(10) NOT NULL
        CHECK (action IN ('Read','Export','Edit','Delete')),
    purpose      VARCHAR(20) NOT NULL
        CHECK (purpose IN ('Safety follow-up','Support','Analysis','Maintenance',
          'Audit','Other')),
    accessed_at  TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);




CREATE INDEX IF NOT EXISTS kb_items_reviewer_idx      ON kb_items (clinical_reviewer);
CREATE INDEX IF NOT EXISTS kb_items_superseded_idx    ON kb_items (superseded_by);
CREATE INDEX IF NOT EXISTS kb_items_search_idx        ON kb_items (topic, language);
CREATE INDEX IF NOT EXISTS organisations_search_idx   ON organisations (governorate, service_type);
CREATE INDEX IF NOT EXISTS health_checkins_user_idx   ON health_checkins (user_pid, checkin_date);
CREATE INDEX IF NOT EXISTS chat_sessions_user_idx     ON chat_sessions (user_pid, started_at);
CREATE INDEX IF NOT EXISTS messages_session_idx       ON messages (session_id, message_timestamp);
CREATE INDEX IF NOT EXISTS messages_content_idx       ON messages (content_id);
CREATE INDEX IF NOT EXISTS safety_events_user_idx     ON safety_events (user_pid);
CREATE INDEX IF NOT EXISTS safety_events_session_idx  ON safety_events (session_id);
CREATE INDEX IF NOT EXISTS safety_events_reviewer_idx ON safety_events (reviewer_id);
CREATE INDEX IF NOT EXISTS safety_events_org_idx      ON safety_events (org_id);
CREATE INDEX IF NOT EXISTS game_attempts_module_idx   ON game_attempts (module_id);
CREATE INDEX IF NOT EXISTS survey_responses_user_idx  ON survey_responses (user_pid);
CREATE INDEX IF NOT EXISTS survey_responses_consent_idx ON survey_responses (consent_id);
CREATE INDEX IF NOT EXISTS data_requests_user_idx     ON data_requests (user_pid);
CREATE INDEX IF NOT EXISTS data_requests_staff_idx    ON data_requests (handled_by);
CREATE INDEX IF NOT EXISTS access_log_staff_idx       ON access_log (staff_id, accessed_at);

CREATE UNIQUE INDEX IF NOT EXISTS consents_one_active
    ON consents (user_pid, consent_purpose) WHERE consent_status = 'Given';

CREATE VIEW IF NOT EXISTS visible_kb_items AS
SELECT * FROM kb_items
WHERE approval_status = 'Clinically approved'
  AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE);

CREATE VIEW IF NOT EXISTS stale_organisations AS
SELECT * FROM organisations
WHERE date(verified_date) < date('now', '-12 months');

CREATE VIEW IF NOT EXISTS safety_queue AS
SELECT * FROM safety_events
ORDER BY CASE severity WHEN 'Critical' THEN 1 WHEN 'High' THEN 2
                       WHEN 'Medium' THEN 3 ELSE 4 END, flagged_at;

CREATE VIEW IF NOT EXISTS dashboard_stats AS
SELECT 'active_users_30d' AS indicator, 'all' AS group_label, count(*) AS value
FROM users WHERE date(last_active_date) >= date('now', '-30 days')
HAVING count(*) >= 5
UNION ALL
SELECT 'messages_by_topic', m.topic_tag, count(*)
FROM messages m JOIN chat_sessions s USING (session_id)
WHERE m.sender_role = 'User' AND m.topic_tag IS NOT NULL
GROUP BY m.topic_tag HAVING count(DISTINCT s.user_pid) >= 5
UNION ALL
SELECT 'average_feedback', 'all', round(avg(m.user_feedback), 2)
FROM messages m JOIN chat_sessions s USING (session_id)
WHERE m.user_feedback IS NOT NULL
HAVING count(DISTINCT s.user_pid) >= 5
UNION ALL
SELECT 'safety_events_by_status', event_status, count(*)
FROM safety_events GROUP BY event_status
HAVING count(DISTINCT user_pid) >= 5;



