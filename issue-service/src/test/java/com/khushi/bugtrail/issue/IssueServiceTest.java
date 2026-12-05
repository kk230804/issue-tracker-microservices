package com.khushi.bugtrail.issue;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.user.Role;
import com.khushi.bugtrail.user.User;
import com.khushi.bugtrail.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock IssueRepository issues;
    @Mock IssueHistoryRepository history;
    @Mock UserRepository users;
    @Mock org.springframework.context.ApplicationEventPublisher events;
    @InjectMocks IssueService service;

    @Test
    void cannotAssignToAReporter() {
        User reporter = new User("r@test.com", "hash", Role.REPORTER);
        Issue issue = new Issue("Bug", "Details", Priority.LOW, reporter);
        when(issues.findById(1L)).thenReturn(Optional.of(issue));
        when(users.findById(2L)).thenReturn(Optional.of(reporter));

        assertThrows(BusinessRuleException.class, () -> service.assign(1L, 2L, "m@test.com"));
        verify(history, never()).save(any());
    }
}
