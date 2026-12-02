
package devtrack_api.service;

import devtrack_api.entity.Activity;
import devtrack_api.entity.Issue;
import devtrack_api.entity.User;

import devtrack_api.repository.ActivityRepository;
import devtrack_api.repository.IssueRepository;
import devtrack_api.repository.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ActivityService activityService;

    private Issue issue;
    private User user;

    @BeforeEach
    void setUp() {
        issue = new Issue();
        issue.setId(1L);

        user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "test@example.com",
                        null
                )
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createActivityShouldSaveActivity() {
        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(activityRepository.save(any(Activity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Activity result = activityService.createActivity(
                1L,
                "UPDATED",
                "Issue updated"
        );

        assertNotNull(result);
        assertEquals("UPDATED", result.getAction());
        assertEquals("Issue updated", result.getDetails());

        verify(activityRepository).save(any(Activity.class));
    }

    @Test
    void createActivityShouldThrowWhenIssueMissing() {
        when(issueRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> activityService.createActivity(
                        1L,
                        "UPDATED",
                        "Details"
                )
        );

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void createActivityShouldThrowWhenUserMissing() {
        when(issueRepository.findById(1L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> activityService.createActivity(
                        1L,
                        "UPDATED",
                        "Details"
                )
        );

        verify(activityRepository, never()).save(any(Activity.class));
    }

    @Test
    void getIssueActivitiesShouldReturnHistory() {
        Activity activity = new Activity();
        activity.setId(1L);
        activity.setIssue(issue);
        activity.setUser(user);
        activity.setAction("UPDATED");
        activity.setDetails("Issue updated");

        when(issueRepository.existsById(1L))
                .thenReturn(true);

        when(activityRepository.findByIssueIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(activity));

        var result = activityService.getIssueActivities(1L);

        assertEquals(1, result.size());
    }

    @Test
    void getIssueActivitiesShouldReturnEmptyList() {
        when(issueRepository.existsById(1L))
                .thenReturn(true);

        when(activityRepository.findByIssueIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        var result = activityService.getIssueActivities(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getIssueActivitiesShouldThrowWhenIssueMissing() {
        when(issueRepository.existsById(1L))
                .thenReturn(false);

        assertThrows(
                RuntimeException.class,
                () -> activityService.getIssueActivities(1L)
        );

        verify(activityRepository, never())
                .findByIssueIdOrderByCreatedAtDesc(anyLong());
    }
}
