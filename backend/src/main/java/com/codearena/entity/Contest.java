package com.codearena.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "contests", indexes = @Index(name = "idx_contests_start", columnList = "starts_at"))
public class Contest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, name = "starts_at")
    private Instant startsAt;
    @Column(nullable = false, name = "ends_at")
    private Instant endsAt;
    @Column(name = "registration_deadline")
    private Instant registrationDeadline;
    @Column(nullable = false, length = 20)
    private String status = ContestStatus.UPCOMING.name();
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "contest_problems",
            joinColumns = @JoinColumn(name = "contest_id"),
            inverseJoinColumns = @JoinColumn(name = "problem_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_contest_problem", columnNames = {"contest_id", "problem_id"}))
    private Set<Problem> problems = new LinkedHashSet<>();
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    public Contest() { }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getStartTime() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public void setStartTime(Instant startTime) { this.startsAt = startTime; }
    public Instant getEndsAt() { return endsAt; }
    public Instant getEndTime() { return endsAt; }
    public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }
    public void setEndTime(Instant endTime) { this.endsAt = endTime; }
    public Instant getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(Instant registrationDeadline) { this.registrationDeadline = registrationDeadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Set<Problem> getProblems() { return Set.copyOf(problems); }
    public void addProblem(Problem problem) { problems.add(problem); }
    public void removeProblem(Problem problem) { problems.remove(problem); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @PrePersist
    void beforeInsert() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void beforeUpdate() { updatedAt = Instant.now(); }
}
