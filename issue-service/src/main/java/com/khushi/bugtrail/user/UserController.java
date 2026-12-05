package com.khushi.bugtrail.user;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.common.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    public record RoleRequest(@NotNull Role role) {}
    public record UserResponse(Long id, String email, Role role) {}

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public UserResponse changeRole(@PathVariable("id") Long id,
                                   @Valid @RequestBody RoleRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getEmail().equals(jwt.getSubject())) {
            throw new BusinessRuleException("You cannot change your own role");
        }
        user.setRole(request.role());
        return new UserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
