package com.ekabotdev.techsupply.unit.user;

import com.ekabotdev.techsupply.common.Role;
import com.ekabotdev.techsupply.user.dto.CreateUserRequest;
import com.ekabotdev.techsupply.user.dto.UserResponse;
import com.ekabotdev.techsupply.user.entity.User;
import com.ekabotdev.techsupply.user.exception.EmailAlreadyExistsException;
import com.ekabotdev.techsupply.user.exception.UsernameAlreadyExistsException;
import com.ekabotdev.techsupply.user.repository.UserRepository;
import com.ekabotdev.techsupply.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUnitTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private final CreateUserRequest request = new CreateUserRequest(
            "jane.manager", "jane@techsupply.com", "Str0ngPassw0rd", Role.MANAGER);

    @Test
    void createUser_shouldSaveUserWithRequestedRoleAndHashedPassword() {

        when(userRepository.existsByUsername("jane.manager")).thenReturn(false);
        when(userRepository.existsByEmail("jane@techsupply.com")).thenReturn(false);
        when(passwordEncoder.encode("Str0ngPassw0rd")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(5L);
            return u;
        });

        UserResponse response = userService.createUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.MANAGER);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.role()).isEqualTo("MANAGER");
        assertThat(response.email()).isEqualTo("jane@techsupply.com");
    }

    @Test
    void createUser_shouldRejectDuplicateUsername() {

        when(userRepository.existsByUsername("jane.manager")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(UsernameAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldRejectDuplicateEmail() {

        when(userRepository.existsByUsername("jane.manager")).thenReturn(false);
        when(userRepository.existsByEmail("jane@techsupply.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }
}