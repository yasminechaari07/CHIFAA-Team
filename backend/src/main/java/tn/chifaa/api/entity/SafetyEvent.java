package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table safety_events : signalements de sécurité (détresse, etc.) et leur suivi. */
@Entity
@Table(name = "safety_events")
public class SafetyEvent {

    @Id
    @Column(name = "event_id")
    private String eventId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private ChatSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private Staff reviewer;

    /** Organisation vers laquelle la personne a été orientée. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id")
    private Organisation organisation;

    @Column(name = "trigger_type", nullable = false)
    private String triggerType;

    /** 'Low', 'Medium', 'High', 'Critical' */
    @Column(name = "severity", nullable = false)
    private String severity;

    /** 'Resource shared', 'Human contacted', 'Referral', 'None needed' */
    @Column(name = "action_taken")
    private String actionTaken;

    /** 'Open', 'In progress', 'Resolved', 'Closed' */
    @Column(name = "event_status", nullable = false)
    private String eventStatus = "Open";

    @Column(name = "flagged_at", nullable = false)
    private String flaggedAt;

    @Column(name = "resolved_at")
    private String resolvedAt;

    /** 'Contacted', 'Attended', 'Declined', 'Unknown', 'N/A' */
    @Column(name = "referral_outcome")
    private String referralOutcome;

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ChatSession getSession() { return session; }
    public void setSession(ChatSession session) { this.session = session; }

    public Staff getReviewer() { return reviewer; }
    public void setReviewer(Staff reviewer) { this.reviewer = reviewer; }

    public Organisation getOrganisation() { return organisation; }
    public void setOrganisation(Organisation organisation) { this.organisation = organisation; }

    public String getTriggerType() { return triggerType; }
    public void setTriggerType(String triggerType) { this.triggerType = triggerType; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getActionTaken() { return actionTaken; }
    public void setActionTaken(String actionTaken) { this.actionTaken = actionTaken; }

    public String getEventStatus() { return eventStatus; }
    public void setEventStatus(String eventStatus) { this.eventStatus = eventStatus; }

    public String getFlaggedAt() { return flaggedAt; }
    public void setFlaggedAt(String flaggedAt) { this.flaggedAt = flaggedAt; }

    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }

    public String getReferralOutcome() { return referralOutcome; }
    public void setReferralOutcome(String referralOutcome) { this.referralOutcome = referralOutcome; }
}
