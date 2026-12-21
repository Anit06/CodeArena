package com.codearena.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "contest_participants", uniqueConstraints = @UniqueConstraint(name = "uk_contest_participant", columnNames = {"contest_id", "user_id"}))
public class ContestParticipant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "contest_id", nullable = false) private Contest contest;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(nullable = false) private Integer score = 0;
    @Column(name = "joined_at", nullable = false, updatable = false) private Instant joinedAt = Instant.now();
    public ContestParticipant() { }
    public Long getId() { return id; }
    public Contest getContest() { return contest; }
    public void setContest(Contest contest) { this.contest = contest; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Instant getJoinedAt() { return joinedAt; }
}
