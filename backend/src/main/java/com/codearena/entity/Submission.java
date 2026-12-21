package com.codearena.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "submissions", indexes = {
        @Index(name = "idx_submission_user_date", columnList = "user_id, submitted_at"),
        @Index(name = "idx_submission_user_problem", columnList = "user_id, problem_id"),
        @Index(name = "idx_submission_status_user_problem", columnList = "status, user_id, problem_id")
})
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "contest_id")
    private Contest contest;
    @Column(name = "source_code", columnDefinition = "MEDIUMTEXT")
    private String sourceCode;
    @Column(nullable = false, length = 30)
    private String status = SubmissionStatus.PENDING.name();
    @Column(nullable = false, length = 40)
    private String language;
    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
    private Integer score;
    @Column(name = "evaluation_details", columnDefinition = "TEXT")
    private String evaluationDetails;
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt = Instant.now();

    public Submission() { }
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Problem getProblem() { return problem; }
    public void setProblem(Problem problem) { this.problem = problem; }
    public Contest getContest() { return contest; }
    public void setContest(Contest contest) { this.contest = contest; }
    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getEvaluationDetails() { return evaluationDetails; }
    public void setEvaluationDetails(String evaluationDetails) { this.evaluationDetails = evaluationDetails; }
    public Instant getSubmittedAt() { return submittedAt; }
}
