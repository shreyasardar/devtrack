
package devtrack_api.service;

import devtrack_api.entity.Notification;
import devtrack_api.entity.User;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.NotificationRepository;
import devtrack_api.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.setEmail("test@example.com");
        user.setName("Test User");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com", null, List.of()
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private Notification createNotification(Long id, User owner) {
        Notification notification = new Notification();
        ReflectionTestUtils.setField(notification, "id", id);
        notification.setMessage("You have a new update");
        notification.setUser(owner);
        return notification;
    }

    @Test
    void createNotificationShouldSaveNotification() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.createNotification(
                1L, "You have a new update"
        );

        assertNotNull(result);
        assertEquals("You have a new update", result.getMessage());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void createNotificationShouldThrowWhenUserMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.createNotification(99L, "Test"));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void getMyNotificationsShouldReturnCurrentUsersNotifications() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(createNotification(2L, user)));

        var result = notificationService.getMyNotifications();

        assertEquals(1, result.size());
    }

    @Test
    void getUnreadNotificationsShouldReturnUnreadNotifications() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(createNotification(2L, user)));

        var result = notificationService.getUnreadNotifications();

        assertEquals(1, result.size());
    }

    @Test
    void markAsReadShouldMarkOwnNotificationAsRead() {
        Notification notification = createNotification(2L, user);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository.findById(2L))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = notificationService.markAsRead(2L);

        assertTrue(notification.isRead());
        assertNotNull(result);
    }

    @Test
    void markAsReadShouldRejectAnotherUsersNotification() {
        User anotherUser = new User();
        ReflectionTestUtils.setField(anotherUser, "id", 99L);

        Notification notification = createNotification(2L, anotherUser);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository.findById(2L))
                .thenReturn(Optional.of(notification));

        assertThrows(AccessDeniedException.class,
                () -> notificationService.markAsRead(2L));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markAsReadShouldThrowWhenNotificationMissing() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.markAsRead(99L));
    }

    @Test
    void getUnreadCountShouldReturnCount() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(notificationRepository.countByUserIdAndIsReadFalse(1L))
                .thenReturn(4L);

        long result = notificationService.getUnreadCount();

        assertEquals(4L, result);
    }

    @Test
    void getMyNotificationsShouldThrowWhenUserMissing() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> notificationService.getMyNotifications());
    }
}
