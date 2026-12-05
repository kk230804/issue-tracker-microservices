package com.khushi.bugtrail.auth;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import com.khushi.bugtrail.common.BusinessRuleException;
import com.khushi.bugtrail.user.Role;
import com.khushi.bugtrail.user.User;
import com.khushi.bugtrail.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwtEncoder;
    private final long expiryMinutes;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwtEncoder,
                       @Value("${app.jwt.expiry-minutes}") long expiryMinutes) {
        this.users = users;
        this.passwords = passwords;
        this.jwtEncoder = jwtEncoder;
        this.expiryMinutes = expiryMinutes;
    }

    public AuthController.RegisterResponse register(AuthController.Credentials request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new BusinessRuleException("Email is already registered");
        }
        // New users are always REPORTER. Nobody can make themselves a manager.
        User user = users.save(new User(email, passwords.encode(request.password()), Role.REPORTER));
        return new AuthController.RegisterResponse(user.getId(), user.getEmail());
    }

    public AuthController.TokenResponse login(AuthController.Credentials request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(expiryMinutes, ChronoUnit.MINUTES))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthController.TokenResponse(token);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
