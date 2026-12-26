package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table access_log : journal des accès du staff (ajout seul, imposé par des triggers SQLite). */
@Entity
@Table(name = "access_log")
public class AccessLog {

    @Id
    @Column(name = "log_id")
    private String logId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    /** Table consultée, ex. 'health_profiles'. */
    @Column(name = "table_name", nullable = false)
    private String tableName;

    /** Identifiant de la ligne consultée. */
    @Column(name = "record_ref", nullable = false)
    private String recordRef;

    /** 'Read', 'Export', 'Edit', 'Delete' */
    @Column(name = "action", nullable = false)
    private String action;

    /** 'Safety follow-up', 'Support', 'Analysis', 'Maintenance', 'Audit', 'Other' */
    @Column(name = "purpose", nullable = false)
    private String purpose;

    @Column(name = "accessed_at", nullable = false)
    private String accessedAt;

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public Staff getStaff() { return staff; }
    public void setStaff(Staff staff) { this.staff = staff; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getRecordRef() { return recordRef; }
    public void setRecordRef(String recordRef) { this.recordRef = recordRef; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getAccessedAt() { return accessedAt; }
    public void setAccessedAt(String accessedAt) { this.accessedAt = accessedAt; }
}
