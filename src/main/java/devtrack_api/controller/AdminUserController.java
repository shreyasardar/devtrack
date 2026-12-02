
package devtrack_api.controller;

import devtrack_api.dto.AdminPasswordResetRequest;
import devtrack_api.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AuthService authService;

    public AdminUserController(AuthService authService) {
        this.authService = authService;
    }

    @PatchMapping("/{email}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> resetPassword(
            @PathVariable String email,
            @Valid @RequestBody AdminPasswordResetRequest request) {

        authService.resetUserPassword(email, request.getPassword());

        return ResponseEntity.ok(
                java.util.Map.of("message", "Password reset successfully")
        );
    }
}
