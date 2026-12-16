package com.ekabotdev.techsupply.user.config;

import com.ekabotdev.techsupply.common.Role;
import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoUserSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DemoUserSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        String email = "demo@techsupply.dev";
        if (!users.existsByEmail(email)) {
            User demo = new User();
            demo.setUsername("demo");                       // <-- the missing field
            demo.setEmail("demo@techsupply.dev");
            demo.setPassword(encoder.encode("Demo1234!"));
            demo.setRole(Role.EMPLOYEE);
            users.save(demo);
        }
    }
}