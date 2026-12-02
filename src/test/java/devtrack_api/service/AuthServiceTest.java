
package devtrack_api.service;

import devtrack_api.dto.RegisterRequest;
import devtrack_api.dto.LoginRequest;
import devtrack_api.dto.AuthResponse;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("encoded-password");
        user.setRole(UserRole.DEVELOPER);
    }

    @Test
    void registerShouldCreateDeveloper() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail(" TEST@EXAMPLE.COM ");
        request.setPassword("password123");

        when(userRepository.existsByEmail(" TEST@EXAMPLE.COM "))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        when(jwtService.generateToken("test@example.com"))
                .thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);

        verify(userRepository).save(argThat(saved ->
                saved.getEmail().equals("test@example.com")
                && saved.getRole() == UserRole.DEVELOPER
                && saved.getPassword().equals("encoded-password")
        ));

        verify(jwtService).generateToken("test@example.com");
    }

    @Test
    void registerShouldRejectExistingEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void loginShouldReturnTokenForValidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail(" TEST@EXAMPLE.COM ");
        request.setPassword("password123");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encoded-password"
        )).thenReturn(true);

        when(jwtService.generateToken("test@example.com"))
                .thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);

        verify(jwtService).generateToken("test@example.com");
    }

    @Test
    void loginShouldRejectUnknownEmail() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void loginShouldRejectIncorrectPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("wrong-password");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrong-password",
                "encoded-password"
        )).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void resetPasswordShouldEncodeAndSaveNewPassword() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("new-password"))
                .thenReturn("new-encoded-password");

        authService.resetUserPassword(
                " TEST@EXAMPLE.COM ",
                "new-password"
        );

        verify(passwordEncoder).encode("new-password");

        verify(userRepository).save(argThat(saved ->
                saved.getPassword().equals("new-encoded-password")
        ));
    }

    @Test
    void resetPasswordShouldThrowForUnknownUser() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> authService.resetUserPassword(
                        "unknown@example.com",
                        "new-password"
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
