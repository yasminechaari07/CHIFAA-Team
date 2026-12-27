package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table data_requests : demandes d'exercice des droits (accès, rectification, suppression...) et incidents. */
@Entity
@Table(name = "data_requests")
public class DataRequest {

    public static final String PENDING = "PENDING";
    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String CLOSED = "CLOSED";

    /** Format 'REQ-001', attribué par l'application. */
    @Id
    @Column(name = "request_id")
    private String requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_pid")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by")
    private Staff handledBy;

    /** 'Access request', 'Rectification', 'Deletion request', 'Consent withdrawal', 'Incident / breach' */
    @Column(name = "record_type", nullable = false)
    private String recordType;

    /** 'PENDING' à l'envoi, puis 'IN_PROGRESS', puis 'CLOSED'. */
    @Column(name = "status", nullable = false)
    private String status = PENDING;

    @Column(name = "received_at", nullable = false)
    private String receivedAt;

    @Column(name = "closed_at")
    private String closedAt;

    @Column(name = "outcome")
    private String outcome;

    /** Notification à l'INPDP effectuée. */
    @Column(name = "inpdp_notified", nullable = false)
    private Boolean inpdpNotified = false;

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Staff getHandledBy() { return handledBy; }
    public void setHandledBy(Staff handledBy) { this.handledBy = handledBy; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReceivedAt() { return receivedAt; }
    public void setReceivedAt(String receivedAt) { this.receivedAt = receivedAt; }

    public String getClosedAt() { return closedAt; }
    public void setClosedAt(String closedAt) { this.closedAt = closedAt; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public Boolean getInpdpNotified() { return inpdpNotified; }
    public void setInpdpNotified(Boolean inpdpNotified) { this.inpdpNotified = inpdpNotified; }
}
