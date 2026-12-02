
package devtrack_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        // 32-byte key required for HMAC-SHA signing
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes()
        );

        jwtService = new JwtService(secret, 86400000L);
    }

    @Test
    void generateTokenShouldReturnToken() {
        String token = jwtService.generateToken("test@example.com");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void extractEmailShouldReturnCorrectEmail() {
        String token = jwtService.generateToken("test@example.com");

        String email = jwtService.extractEmail(token);

        assertEquals("test@example.com", email);
    }

    @Test
    void extractEmailShouldRejectInvalidToken() {
        assertThrows(
                Exception.class,
                () -> jwtService.extractEmail("invalid-token")
        );
    }

    @Test
    void constructorShouldRejectWeakSecret() {
        String weakSecret = Base64.getEncoder().encodeToString(
                "short".getBytes()
        );

        assertThrows(
                Exception.class,
                () -> new JwtService(weakSecret, 86400000L)
        );
    }
}
