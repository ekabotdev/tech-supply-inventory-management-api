package com.ekabotdev.techsupply.user.repository;

import com.ekabotdev.techsupply.common.Role;
import com.ekabotdev.techsupply.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByRole(Role role);
}
