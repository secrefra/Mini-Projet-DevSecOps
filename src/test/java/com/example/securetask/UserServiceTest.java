package com.example.securetask;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.securetask.exception.UsernameAlreadyUsedException;
import com.example.securetask.model.AppUser;
import com.example.securetask.model.Role;
import com.example.securetask.repository.TaskRepository;
import com.example.securetask.repository.UserRepository;
import com.example.securetask.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // coût faible : tests rapides
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, taskRepository, encoder);
    }

    @Test
    void register_storesHashNotPassword_andForcesUserRole() {
        when(userRepository.existsByUsername("bob")).thenReturn(false);
        when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));

        AppUser user = userService.register(TestUsers.form("bob"));

        assertThat(user.getPasswordHash()).isNotEqualTo(TestUsers.PASSWORD).startsWith("$2");
        assertThat(encoder.matches(TestUsers.PASSWORD, user.getPasswordHash())).isTrue();
        assertThat(user.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void register_duplicateUsername_isRejected() {
        when(userRepository.existsByUsername("bob")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(TestUsers.form("bob")))
                .isInstanceOf(UsernameAlreadyUsedException.class);
        verify(userRepository, never()).save(any(AppUser.class));
    }
}
