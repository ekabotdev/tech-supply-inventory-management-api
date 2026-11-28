package com.ekabotdev.techsupply.user.service;

import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
        || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalArgumentException("No Authenticated User found in security context");
        }

            String email = authentication.getName();

            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found with email: " + email));
        }
}
