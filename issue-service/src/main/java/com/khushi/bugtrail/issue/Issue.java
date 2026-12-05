package com.khushi.bugtrail.issue;

import java.time.Instant;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "issues", indexes = {
        @Index(name = "idx_issue_status_priority", columnList = "status, priority"),
        @Index(name = "idx_issue_assignee", columnList = "assignee_id"),
        @Index(name = "idx_issue_reporter", columnList = "reporter_id")
})
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueStatus status = IssueStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant dueAt;

    /** Optimistic locking: stops two people silently overwriting each other. */
    @Version
    private long version;

    protected Issue() {
    }

    public Issue(String title, String description, Priority priority, User reporter) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.reporter = reporter;
        this.createdAt = Instant.now();
        this.dueAt = priority.dueFrom(createdAt);
    }

    public void assignTo(User developer) {
        if (status == IssueStatus.CLOSED) {
            throw new BusinessRuleException("A closed issue cannot be assigned");
        }
        this.assignee = developer;
    }

    public void moveTo(IssueStatus next) {
        if (!status.canMoveTo(next)) {
            throw new BusinessRuleException("Cannot move from " + status + " to " + next);
        }
        if (next == IssueStatus.IN_PROGRESS && assignee == null) {
            throw new BusinessRuleException("Assign a developer before starting work");
        }
        this.status = next;
    }

    public boolean isOverdue(Instant now) {
        boolean unfinished = status == IssueStatus.OPEN || status == IssueStatus.IN_PROGRESS;
        return unfinished && now.isAfter(dueAt);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public IssueStatus getStatus() { return status; }
    public Priority getPriority() { return priority; }
    public User getReporter() { return reporter; }
    public User getAssignee() { return assignee; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDueAt() { return dueAt; }
    public long getVersion() { return version; }
}
