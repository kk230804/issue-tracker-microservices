package com.khushi.bugtrail.issue;

import java.time.Instant;

import jakarta.persistence.*;

/** Audit trail: who did what, and when. */
@Entity
@Table(name = "issue_history", indexes = @Index(name = "idx_history_issue", columnList = "issue_id"))
public class IssueHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issue_id")
    private Issue issue;

    @Column(nullable = false)
    private String changedBy;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private Instant changedAt;

    protected IssueHistory() {
    }

    public IssueHistory(Issue issue, String changedBy, String action) {
        this.issue = issue;
        this.changedBy = changedBy;
        this.action = action;
        this.changedAt = Instant.now();
    }

    public String getChangedBy() { return changedBy; }
    public String getAction() { return action; }
    public Instant getChangedAt() { return changedAt; }
}
