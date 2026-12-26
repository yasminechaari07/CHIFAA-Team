package tn.chifaa.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Table game_attempts : tentatives d'une utilisatrice sur un module. */
@Entity
@Table(name = "game_attempts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_pid", "module_id", "attempt_number"}))
public class GameAttempt {

    @Id
    @Column(name = "attempt_id")
    private String attemptId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_pid", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id", nullable = false)
    private GameModule module;

    /** À partir de 1. */
    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    /** 0 à 100. */
    @Column(name = "pre_score")
    private Integer preScore;

    /** 0 à 100. */
    @Column(name = "quiz_score")
    private Integer quizScore;

    /** 'Started', 'Completed' */
    @Column(name = "completion_status", nullable = false)
    private String completionStatus;

    /** Obligatoire quand le statut est 'Completed'. */
    @Column(name = "completed_at")
    private String completedAt;

    public String getAttemptId() { return attemptId; }
    public void setAttemptId(String attemptId) { this.attemptId = attemptId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public GameModule getModule() { return module; }
    public void setModule(GameModule module) { this.module = module; }

    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }

    public Integer getPreScore() { return preScore; }
    public void setPreScore(Integer preScore) { this.preScore = preScore; }

    public Integer getQuizScore() { return quizScore; }
    public void setQuizScore(Integer quizScore) { this.quizScore = quizScore; }

    public String getCompletionStatus() { return completionStatus; }
    public void setCompletionStatus(String completionStatus) { this.completionStatus = completionStatus; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }
}
