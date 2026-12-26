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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table health_checkins : suivi des effets secondaires à une date donnée. */
@Entity
@Table(name = "health_checkins")
public class HealthCheckin {

    @Id
    @Column(name = "checkin_id")
    private String checkinId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    @Column(name = "checkin_date", nullable = false)
    private String checkinDate;

    /** Table checkin_side_effects. */
    @ElementCollection
    @CollectionTable(name = "checkin_side_effects", joinColumns = @JoinColumn(name = "checkin_id"))
    @Column(name = "side_effect", nullable = false)
    private Set<String> sideEffects = new HashSet<>();

    public String getCheckinId() { return checkinId; }
    public void setCheckinId(String checkinId) { this.checkinId = checkinId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getCheckinDate() { return checkinDate; }
    public void setCheckinDate(String checkinDate) { this.checkinDate = checkinDate; }

    public Set<String> getSideEffects() { return sideEffects; }
    public void setSideEffects(Set<String> sideEffects) { this.sideEffects = sideEffects; }
}
