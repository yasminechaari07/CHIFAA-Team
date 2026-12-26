package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table kb_items : base de connaissances validée cliniquement. */
@Entity
@Table(name = "kb_items")
public class KbItem {

    /** Format 'KB-0001', attribué par l'application. */
    @Id
    @Column(name = "content_id")
    private String contentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clinical_reviewer")
    private Staff clinicalReviewer;

    /** Nouvelle version qui remplace celle-ci. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "superseded_by")
    private KbItem supersededBy;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "topic", nullable = false)
    private String topic;

    @Column(name = "content_text", nullable = false)
    private String contentText;

    /** 'Darija', 'French', 'MSA' */
    @Column(name = "language", nullable = false)
    private String language;

    @Column(name = "source_type", nullable = false)
    private String sourceType;

    @Column(name = "source_reference", nullable = false)
    private String sourceReference;

    /** 'High', 'Moderate', 'Low', 'Expert opinion' */
    @Column(name = "evidence_level")
    private String evidenceLevel;

    /** 'Applies', 'Needs adaptation', 'Not applicable' */
    @Column(name = "local_applicability")
    private String localApplicability;

    /** Format 'v1.0'. */
    @Column(name = "content_version", nullable = false)
    private String contentVersion;

    /** 'Draft', 'Clinically approved', 'Retired' */
    @Column(name = "approval_status", nullable = false)
    private String approvalStatus = "Draft";

    @Column(name = "review_date")
    private String reviewDate;

    @Column(name = "expiry_date")
    private String expiryDate;

    @Column(name = "is_fictional", nullable = false)
    private Boolean fictional = true;

    public String getContentId() { return contentId; }
    public void setContentId(String contentId) { this.contentId = contentId; }

    public Staff getClinicalReviewer() { return clinicalReviewer; }
    public void setClinicalReviewer(Staff clinicalReviewer) { this.clinicalReviewer = clinicalReviewer; }

    public KbItem getSupersededBy() { return supersededBy; }
    public void setSupersededBy(KbItem supersededBy) { this.supersededBy = supersededBy; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getContentText() { return contentText; }
    public void setContentText(String contentText) { this.contentText = contentText; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public String getSourceReference() { return sourceReference; }
    public void setSourceReference(String sourceReference) { this.sourceReference = sourceReference; }

    public String getEvidenceLevel() { return evidenceLevel; }
    public void setEvidenceLevel(String evidenceLevel) { this.evidenceLevel = evidenceLevel; }

    public String getLocalApplicability() { return localApplicability; }
    public void setLocalApplicability(String localApplicability) { this.localApplicability = localApplicability; }

    public String getContentVersion() { return contentVersion; }
    public void setContentVersion(String contentVersion) { this.contentVersion = contentVersion; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getReviewDate() { return reviewDate; }
    public void setReviewDate(String reviewDate) { this.reviewDate = reviewDate; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public Boolean getFictional() { return fictional; }
    public void setFictional(Boolean fictional) { this.fictional = fictional; }
}
