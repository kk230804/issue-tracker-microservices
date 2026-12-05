package com.khushi.bugtrail.config;

import java.util.Locale;

import com.khushi.bugtrail.user.Role;
import com.khushi.bugtrail.user.User;
import com.khushi.bugtrail.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first MANAGER at startup, only if MANAGER_EMAIL and MANAGER_PASSWORD are set. */
@Component
public class ManagerSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public ManagerSeeder(UserRepository users, PasswordEncoder encoder,
                         @Value("${app.manager.email}") String email,
                         @Value("${app.manager.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!email.isBlank() && !password.isBlank() && !users.existsByEmail(email)) {
            users.save(new User(email, encoder.encode(password), Role.MANAGER));
        }
    }
}
