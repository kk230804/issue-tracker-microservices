package com.khushi.bugtrail.issue;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.user.Role;
import com.khushi.bugtrail.user.User;
import org.junit.jupiter.api.Test;

class IssueWorkflowTest {

    private final User reporter = new User("r@test.com", "hash", Role.REPORTER);
    private final User developer = new User("d@test.com", "hash", Role.DEVELOPER);

    private Issue newIssue() {
        return new Issue("Login fails", "Error on submit", Priority.HIGH, reporter);
    }

    @Test
    void openCannotJumpToClosed() {
        assertThrows(BusinessRuleException.class, () -> newIssue().moveTo(IssueStatus.CLOSED));
    }

    @Test
    void workCannotStartWithoutAssignee() {
        assertThrows(BusinessRuleException.class, () -> newIssue().moveTo(IssueStatus.IN_PROGRESS));
    }

    @Test
    void fullLifecycleWorks() {
        Issue issue = newIssue();
        issue.assignTo(developer);
        issue.moveTo(IssueStatus.IN_PROGRESS);
        issue.moveTo(IssueStatus.RESOLVED);
        issue.moveTo(IssueStatus.CLOSED);
        assertEquals(IssueStatus.CLOSED, issue.getStatus());
        assertThrows(BusinessRuleException.class, () -> issue.assignTo(developer));
    }

    @Test
    void highPriorityIsOverdueAfterThreeDays() {
        Issue issue = newIssue();
        assertFalse(issue.isOverdue(Instant.now()));
        assertTrue(issue.isOverdue(Instant.now().plus(Duration.ofDays(4))));
    }
}
