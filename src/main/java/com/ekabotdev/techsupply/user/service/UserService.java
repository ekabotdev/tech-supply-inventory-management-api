package com.ekabotdev.techsupply.user.service;


import com.ekabotdev.techsupply.common.Role;
import com.ekabotdev.techsupply.user.dto.RegisterRequest;
import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.exception.EmailAlreadyExistsException;
import com.ekabotdev.techsupply.user.exception.UsernameAlreadyExistsException;
import com.ekabotdev.techsupply.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));


        user.setRole(Role.EMPLOYEE);

        return userRepository.save(user);
    }
}
