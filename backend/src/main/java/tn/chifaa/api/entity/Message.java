package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Table messages : messages d'une session de chat. */
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @Column(name = "message_id")
    private String messageId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;

    /** Contenu de la base de connaissances utilisé pour la réponse. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id")
    private KbItem content;

    /** 'User', 'AI', 'Human reviewer' */
    @Column(name = "sender_role", nullable = false)
    private String senderRole;

    @Column(name = "message_timestamp", nullable = false)
    private String messageTimestamp;

    @Column(name = "message_text", nullable = false)
    private String messageText;

    /** 'Darija', 'French', 'MSA', 'Mixed' */
    @Column(name = "detected_language")
    private String detectedLanguage;

    @Column(name = "topic_tag")
    private String topicTag;

    @Column(name = "distress_flag", nullable = false)
    private Boolean distressFlag = false;

    @Column(name = "rephrase_flag", nullable = false)
    private Boolean rephraseFlag = false;

    @Column(name = "error_flag", nullable = false)
    private Boolean errorFlag = false;

    @Column(name = "response_latency_ms")
    private Integer responseLatencyMs;

    /** Format 'KB-20261226'. */
    @Column(name = "kb_version")
    private String kbVersion;

    /** Note de 1 à 5. */
    @Column(name = "user_feedback")
    private Integer userFeedback;

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public ChatSession getSession() { return session; }
    public void setSession(ChatSession session) { this.session = session; }

    public KbItem getContent() { return content; }
    public void setContent(KbItem content) { this.content = content; }

    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }

    public String getMessageTimestamp() { return messageTimestamp; }
    public void setMessageTimestamp(String messageTimestamp) { this.messageTimestamp = messageTimestamp; }

    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }

    public String getDetectedLanguage() { return detectedLanguage; }
    public void setDetectedLanguage(String detectedLanguage) { this.detectedLanguage = detectedLanguage; }

    public String getTopicTag() { return topicTag; }
    public void setTopicTag(String topicTag) { this.topicTag = topicTag; }

    public Boolean getDistressFlag() { return distressFlag; }
    public void setDistressFlag(Boolean distressFlag) { this.distressFlag = distressFlag; }

    public Boolean getRephraseFlag() { return rephraseFlag; }
    public void setRephraseFlag(Boolean rephraseFlag) { this.rephraseFlag = rephraseFlag; }

    public Boolean getErrorFlag() { return errorFlag; }
    public void setErrorFlag(Boolean errorFlag) { this.errorFlag = errorFlag; }

    public Integer getResponseLatencyMs() { return responseLatencyMs; }
    public void setResponseLatencyMs(Integer responseLatencyMs) { this.responseLatencyMs = responseLatencyMs; }

    public String getKbVersion() { return kbVersion; }
    public void setKbVersion(String kbVersion) { this.kbVersion = kbVersion; }

    public Integer getUserFeedback() { return userFeedback; }
    public void setUserFeedback(Integer userFeedback) { this.userFeedback = userFeedback; }
}
