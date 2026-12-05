package com.khushi.bugtrail.issue;

import java.util.List;

import com.khushi.bugtrail.issue.IssueDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Controller: only handles HTTP. All rules live in the service and entity. */
@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService service;

    public IssueController(IssueService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse create(@Valid @RequestBody CreateRequest request,
                                @AuthenticationPrincipal Jwt jwt) {
        return service.create(request, jwt.getSubject());
    }

    @GetMapping
    public PageResponse search(@RequestParam(name = "status", required = false) IssueStatus status,
                               @RequestParam(name = "priority", required = false) Priority priority,
                               @RequestParam(name = "q", required = false) String q,
                               @RequestParam(name = "page", defaultValue = "0") int page,
                               @RequestParam(name = "size", defaultValue = "10") int size,
                               @AuthenticationPrincipal Jwt jwt) {
        return service.search(status, priority, q, page, size, jwt.getSubject());
    }

    @GetMapping("/{id}")
    public IssueResponse get(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.get(id, jwt.getSubject());
    }

    @PatchMapping("/{id}/assignee")
    @PreAuthorize("hasRole('MANAGER')")
    public IssueResponse assign(@PathVariable("id") Long id,
                                @Valid @RequestBody AssignRequest request,
                                @AuthenticationPrincipal Jwt jwt) {
        return service.assign(id, request.developerId(), jwt.getSubject());
    }

    @PatchMapping("/{id}/status")
    public IssueResponse changeStatus(@PathVariable("id") Long id,
                                      @Valid @RequestBody StatusRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        return service.changeStatus(id, request, jwt.getSubject());
    }

    @GetMapping("/{id}/history")
    public List<HistoryResponse> history(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.history(id, jwt.getSubject());
    }
}
