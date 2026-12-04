
package devtrack_api.service;

import devtrack_api.config.AdminBootstrap;

import devtrack_api.entity.User;
import devtrack_api.enums.UserRole;
import devtrack_api.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminBootstrap adminBootstrap;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
                adminBootstrap, "adminEmail", "ADMIN@EXAMPLE.COM"
        );
        ReflectionTestUtils.setField(
                adminBootstrap, "adminPassword", "very-secure-password"
        );
        ReflectionTestUtils.setField(
                adminBootstrap, "adminName", "Test Admin"
        );
    }

    @Test
    void shouldSkipWhenCredentialsAreMissing() {
        ReflectionTestUtils.setField(adminBootstrap, "adminEmail", "");
        ReflectionTestUtils.setField(adminBootstrap, "adminPassword", "");

        adminBootstrap.run();

        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void shouldSkipWhenAdminAlreadyExists() {
        when(userRepository.existsByEmail("admin@example.com"))
                .thenReturn(true);

        adminBootstrap.run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldCreateAdminSuccessfully() {
        when(userRepository.existsByEmail("admin@example.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("very-secure-password"))
                .thenReturn("encoded-password");

        adminBootstrap.run();

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("admin@example.com")
                && user.getName().equals("Test Admin")
                && user.getRole() == UserRole.ADMIN
                && user.getPassword().equals("encoded-password")
        ));
    }

    @Test
    void shouldRejectPasswordShorterThan12Characters() {
        ReflectionTestUtils.setField(
                adminBootstrap, "adminPassword", "short"
        );

        when(userRepository.existsByEmail("admin@example.com"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> adminBootstrap.run()
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldRejectPasswordLongerThan72Utf8Bytes() {
        ReflectionTestUtils.setField(
                adminBootstrap, "adminPassword", "a".repeat(73)
        );

        when(userRepository.existsByEmail("admin@example.com"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> adminBootstrap.run()
        );

        verify(userRepository, never()).save(any());
    }
}
