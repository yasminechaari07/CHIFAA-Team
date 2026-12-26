package tn.chifaa.api.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Table health_profiles : profil de santé, au plus un par utilisatrice (clé = user_pid). */
@Entity
@Table(name = "health_profiles")
public class HealthProfile {

    @Id
    @Column(name = "user_pid")
    private String userPid;

    /** La clé primaire est celle de l'utilisatrice. */
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid")
    private User user;

    /** 'Breast', 'Cervical', 'Other', 'Prefer not to say' */
    @Column(name = "cancer_type")
    private String cancerType;

    @Column(name = "care_phase")
    private String carePhase;

    /** '<1 yr', '1–2 yrs', '3–5 yrs', '>5 yrs' */
    @Column(name = "diagnosis_period_band")
    private String diagnosisPeriodBand;

    @Column(name = "diagnosis_year")
    private Integer diagnosisYear;

    /** 'Public hospital', 'Private clinic', 'Abroad', 'Prefer not to say' */
    @Column(name = "facility_type")
    private String facilityType;

    @Column(name = "fertility_info_interest")
    private Boolean fertilityInfoInterest;

    @Column(name = "health_consent_version", nullable = false)
    private String healthConsentVersion;

    @Column(name = "updated_at", nullable = false)
    private String updatedAt;

    /** Table health_profile_treatments : 'Surgery', 'Chemotherapy', 'Radiotherapy', ... */
    @ElementCollection
    @CollectionTable(name = "health_profile_treatments", joinColumns = @JoinColumn(name = "user_pid"))
    @Column(name = "treatment_type", nullable = false)
    private Set<String> treatments = new HashSet<>();

    public String getUserPid() { return userPid; }
    public void setUserPid(String userPid) { this.userPid = userPid; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getCancerType() { return cancerType; }
    public void setCancerType(String cancerType) { this.cancerType = cancerType; }

    public String getCarePhase() { return carePhase; }
    public void setCarePhase(String carePhase) { this.carePhase = carePhase; }

    public String getDiagnosisPeriodBand() { return diagnosisPeriodBand; }
    public void setDiagnosisPeriodBand(String diagnosisPeriodBand) { this.diagnosisPeriodBand = diagnosisPeriodBand; }

    public Integer getDiagnosisYear() { return diagnosisYear; }
    public void setDiagnosisYear(Integer diagnosisYear) { this.diagnosisYear = diagnosisYear; }

    public String getFacilityType() { return facilityType; }
    public void setFacilityType(String facilityType) { this.facilityType = facilityType; }

    public Boolean getFertilityInfoInterest() { return fertilityInfoInterest; }
    public void setFertilityInfoInterest(Boolean fertilityInfoInterest) { this.fertilityInfoInterest = fertilityInfoInterest; }

    public String getHealthConsentVersion() { return healthConsentVersion; }
    public void setHealthConsentVersion(String healthConsentVersion) { this.healthConsentVersion = healthConsentVersion; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public Set<String> getTreatments() { return treatments; }
    public void setTreatments(Set<String> treatments) { this.treatments = treatments; }
}
