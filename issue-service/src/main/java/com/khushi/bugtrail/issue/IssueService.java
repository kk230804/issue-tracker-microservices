package com.khushi.bugtrail.issue;

import java.util.List;
import java.util.Locale;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.common.NotFoundException;
import com.khushi.bugtrail.issue.IssueDtos.*;
import com.khushi.bugtrail.user.Role;
import com.khushi.bugtrail.user.User;
import com.khushi.bugtrail.user.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class IssueService {

    private final IssueRepository issues;
    private final IssueHistoryRepository history;
    private final UserRepository users;

    private final ApplicationEventPublisher events;

    public IssueService(IssueRepository issues, IssueHistoryRepository history, UserRepository users,
                        ApplicationEventPublisher events) {
        this.events = events;
        this.issues = issues;
        this.history = history;
        this.users = users;
    }

    public IssueResponse create(CreateRequest request, String email) {
        User reporter = currentUser(email);
        Issue issue = issues.save(new Issue(request.title(), request.description(),
                request.priority(), reporter));
        record(issue, email, "Created");
        return IssueResponse.from(issue);
    }

    @Transactional(readOnly = true)
    public PageResponse search(IssueStatus status, Priority priority, String text,
                               int page, int size, String email) {
        User user = currentUser(email);
        Specification<Issue> spec = (root, query, cb) -> cb.conjunction();
        if (user.getRole() == Role.REPORTER) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("reporter").get("id"), user.getId()));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (text != null && !text.isBlank()) {
            String pattern = "%" + text.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), pattern));
        }
        // Limits stop a client from asking for a million rows.
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "id"));
        Page<Issue> result = issues.findAll(spec, pageable);
        return new PageResponse(result.getContent().stream().map(IssueResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public IssueResponse get(Long id, String email) {
        return IssueResponse.from(visibleIssue(id, currentUser(email)));
    }

    public IssueResponse assign(Long id, Long developerId, String email) {
        Issue issue = findIssue(id);
        User developer = users.findById(developerId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (developer.getRole() != Role.DEVELOPER) {
            throw new BusinessRuleException("Issues can only be assigned to a DEVELOPER");
        }
        issue.assignTo(developer);
        record(issue, email, "Assigned to " + developer.getEmail());
        return IssueResponse.from(issues.saveAndFlush(issue));
    }

    public IssueResponse changeStatus(Long id, StatusRequest request, String email) {
        User user = currentUser(email);
        Issue issue = findIssue(id);
        boolean isAssignee = issue.getAssignee() != null
                && issue.getAssignee().getEmail().equals(user.getEmail());
        if (user.getRole() != Role.MANAGER && !isAssignee) {
            throw new AccessDeniedException("Only the assignee or a manager can change status");
        }
        if (issue.getVersion() != request.version()) {
            throw new BusinessRuleException("Someone else updated this issue. Reload and try again.");
        }
        IssueStatus old = issue.getStatus();
        issue.moveTo(request.status());
        record(issue, email, "Status " + old + " -> " + request.status());
        return IssueResponse.from(issues.saveAndFlush(issue));
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> history(Long id, String email) {
        visibleIssue(id, currentUser(email));
        return history.findByIssueIdOrderByIdAsc(id).stream()
                .map(h -> new HistoryResponse(h.getChangedBy(), h.getAction(), h.getChangedAt()))
                .toList();
    }

    private Issue visibleIssue(Long id, User user) {
        Issue issue = findIssue(id);
        if (user.getRole() == Role.REPORTER && !issue.getReporter().getEmail().equals(user.getEmail())) {
            throw new NotFoundException("Issue not found"); // do not reveal that it exists
        }
        return issue;
    }

    private Issue findIssue(Long id) {
        return issues.findById(id).orElseThrow(() -> new NotFoundException("Issue not found"));
    }

    private User currentUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void record(Issue issue, String email, String action) {
        history.save(new IssueHistory(issue, email, action));
        events.publishEvent(new IssueChanged(issue.getId(), action + " by " + email));
    }
}
