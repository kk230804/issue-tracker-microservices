package com.khushi.bugtrail.issue;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTOs: the shapes of data going in and out of the API. */
public final class IssueDtos {

    private IssueDtos() {
    }

    public record CreateRequest(@NotBlank @Size(max = 120) String title,
                                @NotBlank @Size(max = 2000) String description,
                                @NotNull Priority priority) {}

    public record AssignRequest(@NotNull Long developerId) {}

    public record StatusRequest(@NotNull IssueStatus status, @NotNull Long version) {}

    public record IssueResponse(Long id, String title, String description, IssueStatus status,
                                Priority priority, String reporter, String assignee,
                                Instant createdAt, Instant dueAt, boolean overdue, long version) {

        static IssueResponse from(Issue i) {
            return new IssueResponse(i.getId(), i.getTitle(), i.getDescription(), i.getStatus(),
                    i.getPriority(), i.getReporter().getEmail(),
                    i.getAssignee() == null ? null : i.getAssignee().getEmail(),
                    i.getCreatedAt(), i.getDueAt(), i.isOverdue(Instant.now()), i.getVersion());
        }
    }

    public record HistoryResponse(String changedBy, String action, Instant changedAt) {}

    public record PageResponse(List<IssueResponse> items, int page, int size, long totalItems) {}
}
