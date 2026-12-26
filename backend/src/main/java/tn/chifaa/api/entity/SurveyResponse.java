package tn.chifaa.api.entity;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table survey_responses : réponses aux questionnaires de suivi. */
@Entity
@Table(name = "survey_responses")
public class SurveyResponse {

    @Id
    @Column(name = "response_id")
    private String responseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    /** Consentement 'Survey' qui autorise cette réponse. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "consent_id", nullable = false)
    private Consent consent;

    /** Format 'W1', 'W2', ... */
    @Column(name = "survey_wave", nullable = false)
    private String surveyWave;

    @Column(name = "survey_date", nullable = false)
    private String surveyDate;

    /** '<1 yr', '1–2 yrs', '3–5 yrs', '>5 yrs' */
    @Column(name = "time_since_diagnosis_band")
    private String timeSinceDiagnosisBand;

    @Column(name = "quality_of_life_score")
    private BigDecimal qualityOfLifeScore;

    /** Note de 1 à 5. */
    @Column(name = "chifaa_satisfaction")
    private Integer chifaaSatisfaction;

    @Column(name = "open_comments")
    private String openComments;

    /** Table survey_unmet_needs : 'Information', 'Emotional', 'Financial', 'Legal', 'Fertility', 'Practical', 'Other'. */
    @ElementCollection
    @CollectionTable(name = "survey_unmet_needs", joinColumns = @JoinColumn(name = "response_id"))
    @Column(name = "need", nullable = false)
    private Set<String> unmetNeeds = new HashSet<>();

    /** Table survey_support_sources : 'Family', 'Peers', 'Association', 'Clinician', 'Online', 'CHIFAA'. */
    @ElementCollection
    @CollectionTable(name = "survey_support_sources", joinColumns = @JoinColumn(name = "response_id"))
    @Column(name = "source", nullable = false)
    private Set<String> supportSources = new HashSet<>();

    public String getResponseId() { return responseId; }
    public void setResponseId(String responseId) { this.responseId = responseId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Consent getConsent() { return consent; }
    public void setConsent(Consent consent) { this.consent = consent; }

    public String getSurveyWave() { return surveyWave; }
    public void setSurveyWave(String surveyWave) { this.surveyWave = surveyWave; }

    public String getSurveyDate() { return surveyDate; }
    public void setSurveyDate(String surveyDate) { this.surveyDate = surveyDate; }

    public String getTimeSinceDiagnosisBand() { return timeSinceDiagnosisBand; }
    public void setTimeSinceDiagnosisBand(String timeSinceDiagnosisBand) { this.timeSinceDiagnosisBand = timeSinceDiagnosisBand; }

    public BigDecimal getQualityOfLifeScore() { return qualityOfLifeScore; }
    public void setQualityOfLifeScore(BigDecimal qualityOfLifeScore) { this.qualityOfLifeScore = qualityOfLifeScore; }

    public Integer getChifaaSatisfaction() { return chifaaSatisfaction; }
    public void setChifaaSatisfaction(Integer chifaaSatisfaction) { this.chifaaSatisfaction = chifaaSatisfaction; }

    public String getOpenComments() { return openComments; }
    public void setOpenComments(String openComments) { this.openComments = openComments; }

    public Set<String> getUnmetNeeds() { return unmetNeeds; }
    public void setUnmetNeeds(Set<String> unmetNeeds) { this.unmetNeeds = unmetNeeds; }

    public Set<String> getSupportSources() { return supportSources; }
    public void setSupportSources(Set<String> supportSources) { this.supportSources = supportSources; }
}
