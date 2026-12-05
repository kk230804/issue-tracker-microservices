package com.khushi.notification;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class NotificationController {

    public record NewNotification(@NotNull Long issueId, @NotBlank @Size(max = 500) String message) {}

    private final NotificationRepository repository;
    private final String internalKey;

    public NotificationController(NotificationRepository repository,
                                  @Value("${app.internal-key}") String internalKey) {
        this.repository = repository;
        this.internalKey = internalKey;
    }

    /** Only for other services. The gateway does not route /internal. */
    @PostMapping("/internal/notifications")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestHeader(name = "X-Internal-Key", required = false) String key,
                       @Valid @RequestBody NewNotification request) {
        if (internalKey.isBlank() || key == null || !MessageDigest.isEqual(
                internalKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        repository.save(request.issueId(), request.message());
    }

    @GetMapping("/api/notifications")
    @PreAuthorize("hasRole('MANAGER')")
    public List<NotificationRepository.Notification> latest() {
        return repository.latest();
    }
}
