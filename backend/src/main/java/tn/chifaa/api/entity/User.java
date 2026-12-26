package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Table users : utilisatrice pseudonymisée (aucune donnée identifiante ici, voir Identity). */
@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(name = "user_pid")
    private String userPid;

    /** '18–29', '30–39', '40–49', '50–59', '60+' */
    @Column(name = "age_band", nullable = false)
    private String ageBand;

    /** Code ISO du gouvernorat, ex. 'TN-11'. */
    @Column(name = "governorate", nullable = false)
    private String governorate;

    /** 'Darija', 'French', 'MSA', 'Mixed' */
    @Column(name = "preferred_language", nullable = false)
    private String preferredLanguage;

    /** 'App', 'Web', 'WhatsApp', 'Voice' */
    @Column(name = "access_channel")
    private String accessChannel;

    /** Doit valoir true (CHECK = 1). */
    @Column(name = "age_confirmed_18plus", nullable = false)
    private Boolean ageConfirmed18plus;

    @Column(name = "registration_date", nullable = false)
    private String registrationDate;

    @Column(name = "last_active_date")
    private String lastActiveDate;

    public String getUserPid() { return userPid; }
    public void setUserPid(String userPid) { this.userPid = userPid; }

    public String getAgeBand() { return ageBand; }
    public void setAgeBand(String ageBand) { this.ageBand = ageBand; }

    public String getGovernorate() { return governorate; }
    public void setGovernorate(String governorate) { this.governorate = governorate; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    public String getAccessChannel() { return accessChannel; }
    public void setAccessChannel(String accessChannel) { this.accessChannel = accessChannel; }

    public Boolean getAgeConfirmed18plus() { return ageConfirmed18plus; }
    public void setAgeConfirmed18plus(Boolean ageConfirmed18plus) { this.ageConfirmed18plus = ageConfirmed18plus; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }

    public String getLastActiveDate() { return lastActiveDate; }
    public void setLastActiveDate(String lastActiveDate) { this.lastActiveDate = lastActiveDate; }
}
