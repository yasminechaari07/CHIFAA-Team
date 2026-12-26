package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table consents : consentements par finalité. */
@Entity
@Table(name = "consents")
public class Consent {

    /** Format 'CS-00001', attribué par l'application. */
    @Id
    @Column(name = "consent_id")
    private String consentId;

    /** Peut devenir null si l'utilisatrice est supprimée (ON DELETE SET NULL). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    /** 'Service use', 'Health data', 'AI training reuse', 'Research interview', 'Survey', 'Usability test', 'Recording' */
    @Column(name = "consent_purpose", nullable = false)
    private String consentPurpose;

    /** Format 'v0.1'. */
    @Column(name = "consent_version", nullable = false)
    private String consentVersion;

    /** 'Given', 'Withdrawn', 'Expired' */
    @Column(name = "consent_status", nullable = false)
    private String consentStatus;

    @Column(name = "given_at", nullable = false)
    private String givenAt;

    /** Obligatoire quand le statut est 'Withdrawn'. */
    @Column(name = "withdrawn_at")
    private String withdrawnAt;

    /** 'In-app', 'Written form', 'Recorded verbal' */
    @Column(name = "capture_method", nullable = false)
    private String captureMethod;

    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getConsentPurpose() { return consentPurpose; }
    public void setConsentPurpose(String consentPurpose) { this.consentPurpose = consentPurpose; }

    public String getConsentVersion() { return consentVersion; }
    public void setConsentVersion(String consentVersion) { this.consentVersion = consentVersion; }

    public String getConsentStatus() { return consentStatus; }
    public void setConsentStatus(String consentStatus) { this.consentStatus = consentStatus; }

    public String getGivenAt() { return givenAt; }
    public void setGivenAt(String givenAt) { this.givenAt = givenAt; }

    public String getWithdrawnAt() { return withdrawnAt; }
    public void setWithdrawnAt(String withdrawnAt) { this.withdrawnAt = withdrawnAt; }

    public String getCaptureMethod() { return captureMethod; }
    public void setCaptureMethod(String captureMethod) { this.captureMethod = captureMethod; }
}
