
package devtrack_api.service;

import devtrack_api.dto.IssueRequest;
import devtrack_api.entity.Issue;
import devtrack_api.entity.Project;
import devtrack_api.entity.User;
import devtrack_api.entity.Label;
import devtrack_api.enums.IssueStatus;
import devtrack_api.enums.IssuePriority;
import devtrack_api.enums.UserRole;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.IssueRepository;
import devtrack_api.repository.ProjectRepository;
import devtrack_api.repository.UserRepository;
import devtrack_api.repository.LabelRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock private IssueRepository issueRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private LabelRepository labelRepository;
    @Mock private ActivityService activityService;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private IssueService issueService;

    private Project createProject() {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);
        project.setName("DevTrack");
        return project;
    }

    private Issue createIssue() {
        Issue issue = new Issue();
        ReflectionTestUtils.setField(issue, "id", 2L);
        issue.setTitle("Fix login bug");
        issue.setDescription("Login is failing");
        issue.setStatus(IssueStatus.OPEN);
        issue.setPriority(IssuePriority.HIGH);
        issue.setProject(createProject());
        return issue;
    }

    private IssueRequest createRequest() {
        IssueRequest request = new IssueRequest();
        request.setTitle("Fix login bug");
        request.setDescription("Login is failing");
        request.setPriority(IssuePriority.HIGH);
        return request;
    }

    @Test
    void createIssueShouldSaveIssueAndLogActivity() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> {
                    Issue issue = invocation.getArgument(0);
                    ReflectionTestUtils.setField(issue, "id", 2L);
                    return issue;
                });

        var result = issueService.createIssue(1L, createRequest());

        assertNotNull(result);
        verify(issueRepository).save(any(Issue.class));
        verify(activityService).createActivity(
                eq(2L), eq("ISSUE_CREATED"), contains("HIGH")
        );
    }

    @Test
    void createIssueShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.createIssue(1L, createRequest()));

        verify(issueRepository, never()).save(any());
    }

    @Test
    void getIssueByIdShouldReturnIssue() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));

        assertNotNull(issueService.getIssueById(1L, 2L));
    }

    @Test
    void getIssueByIdShouldThrowWhenIssueMissing() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.getIssueById(1L, 2L));
    }

    @Test
    void getIssueByIdShouldRejectWrongProject() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.getIssueById(99L, 2L));
    }

    @Test
    void getProjectIssuesShouldReturnPage() {
        when(projectRepository.existsById(1L)).thenReturn(true);

        when(issueRepository.searchAndFilterIssues(
                eq(1L),
                eq(""),
                isNull(),
                isNull(),
                any()
        )).thenReturn(new PageImpl<>(List.of(createIssue())));

        var result = issueService.getProjectIssues(
                1L, null, null, null, 0, 10, "createdAt", "DESC"
        );

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getProjectIssuesShouldRejectMissingProject() {
        when(projectRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.getProjectIssues(
                        1L, null, null, null, 0, 10, "createdAt", "DESC"
                ));
    }

    @Test
    void getProjectIssuesShouldRejectInvalidPage() {
        when(projectRepository.existsById(1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> issueService.getProjectIssues(
                        1L, null, null, null, -1, 10, "createdAt", "DESC"
                ));
    }

    @Test
    void getProjectIssuesShouldRejectInvalidSize() {
        when(projectRepository.existsById(1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> issueService.getProjectIssues(
                        1L, null, null, null, 0, 101, "createdAt", "DESC"
                ));
    }

    @Test
    void getProjectIssuesShouldRejectInvalidSortField() {
        when(projectRepository.existsById(1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> issueService.getProjectIssues(
                        1L, null, null, null, 0, 10, "password", "DESC"
                ));
    }

    @Test
    void updateIssueStatusShouldAllowValidTransition() {
        Issue issue = createIssue();

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = issueService.updateIssueStatus(
                1L, 2L, IssueStatus.IN_PROGRESS
        );

        assertNotNull(result);
        assertEquals(IssueStatus.IN_PROGRESS, issue.getStatus());

        verify(activityService).createActivity(
                2L,
                "STATUS_CHANGED",
                "Status changed from OPEN to IN_PROGRESS"
        );
    }

    @Test
    void updateIssueStatusShouldRejectInvalidTransition() {
        Issue issue = createIssue();

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        assertThrows(IllegalArgumentException.class,
                () -> issueService.updateIssueStatus(
                        1L, 2L, IssueStatus.DONE
                ));

        verify(issueRepository, never()).save(any());
    }

    @Test
    void updateIssueShouldUpdateDetailsAndLogActivity() {
        Issue issue = createIssue();

        IssueRequest request = new IssueRequest();
        request.setTitle("Updated title");
        request.setDescription("Updated description");
        request.setPriority(IssuePriority.CRITICAL);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = issueService.updateIssue(1L, 2L, request);

        assertNotNull(result);
        assertEquals("Updated title", issue.getTitle());
        assertEquals("Updated description", issue.getDescription());

        verify(activityService).createActivity(
                eq(2L), eq("ISSUE_UPDATED"), contains("Title changed")
        );
    }

    @Test
    void updateIssueShouldNotLogActivityWhenNothingChanges() {
        Issue issue = createIssue();

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        issueService.updateIssue(1L, 2L, createRequest());

        verify(activityService, never()).createActivity(
                eq(2L), eq("ISSUE_UPDATED"), anyString()
        );
    }

    @Test
    void deleteIssueShouldDeleteExistingIssue() {
        Issue issue = createIssue();

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        issueService.deleteIssue(1L, 2L);

        verify(issueRepository).delete(issue);
    }

    @Test
    void deleteIssueShouldRejectWrongProject() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.deleteIssue(99L, 2L));

        verify(issueRepository, never()).delete(any());
    }

    @Test
    void assignIssueShouldAssignDeveloperAndNotify() {
        Issue issue = createIssue();

        User developer = new User();
        ReflectionTestUtils.setField(developer, "id", 5L);
        developer.setName("Developer");
        developer.setRole(UserRole.DEVELOPER);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(developer));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = issueService.assignIssue(1L, 2L, 5L);

        assertNotNull(result);
        assertEquals(developer, issue.getAssignee());

        verify(activityService).createActivity(
                2L, "ISSUE_ASSIGNED", "Issue assigned to Developer"
        );

        verify(notificationService).createNotification(
                5L, "You have been assigned issue #2: Fix login bug"
        );
    }

    @Test
    void assignIssueShouldRejectNonDeveloper() {
        Issue issue = createIssue();

        User manager = new User();
        manager.setRole(UserRole.MANAGER);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(userRepository.findById(5L))
                .thenReturn(Optional.of(manager));

        assertThrows(IllegalArgumentException.class,
                () -> issueService.assignIssue(1L, 2L, 5L));

        verify(issueRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    void assignIssueShouldThrowWhenUserMissing() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));

        when(userRepository.findById(5L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> issueService.assignIssue(1L, 2L, 5L));
    }

    @Test
    void assignLabelShouldAddLabelAndLogActivity() {
        Issue issue = createIssue();
        issue.setLabels(new java.util.HashSet<>());

        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 7L);
        label.setName("Bug");
        label.setProject(createProject());

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(labelRepository.findByIdAndProjectId(7L, 1L))
                .thenReturn(Optional.of(label));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        issueService.assignLabel(1L, 2L, 7L);

        assertTrue(issue.getLabels().contains(label));

        verify(activityService).createActivity(
                2L, "LABEL_ASSIGNED", "Label 'Bug' assigned to issue"
        );
    }

    @Test
    void assignLabelShouldNotLogWhenAlreadyAssigned() {
        Issue issue = createIssue();

        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 7L);
        label.setName("Bug");
        label.setProject(createProject());

        issue.setLabels(new java.util.HashSet<>());
        issue.getLabels().add(label);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(labelRepository.findByIdAndProjectId(7L, 1L))
                .thenReturn(Optional.of(label));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        issueService.assignLabel(1L, 2L, 7L);

        verify(activityService, never()).createActivity(
                eq(2L), eq("LABEL_ASSIGNED"), anyString()
        );
    }

    @Test
    void removeLabelShouldRemoveAssignedLabel() {
        Issue issue = createIssue();

        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 7L);
        label.setName("Bug");
        label.setProject(createProject());

        issue.setLabels(new java.util.HashSet<>());
        issue.getLabels().add(label);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(labelRepository.findByIdAndProjectId(7L, 1L))
                .thenReturn(Optional.of(label));

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        issueService.removeLabel(1L, 2L, 7L);

        assertFalse(issue.getLabels().contains(label));

        verify(activityService).createActivity(
                2L, "LABEL_REMOVED", "Label 'Bug' removed from issue"
        );
    }

    @Test
    void removeLabelShouldThrowWhenLabelNotAssigned() {
        Issue issue = createIssue();
        issue.setLabels(new java.util.HashSet<>());

        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 7L);
        label.setProject(createProject());

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        when(labelRepository.findByIdAndProjectId(7L, 1L))
                .thenReturn(Optional.of(label));

        assertThrows(IllegalArgumentException.class,
                () -> issueService.removeLabel(1L, 2L, 7L));
    }

    @Test
    void getIssuesByLabelShouldReturnMatchingIssues() {
        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 7L);
        label.setProject(createProject());

        when(labelRepository.findByIdAndProjectId(7L, 1L))
                .thenReturn(Optional.of(label));

        when(issueRepository.findDistinctByProjectIdAndLabelsId(1L, 7L))
                .thenReturn(List.of(createIssue()));

        var result = issueService.getIssuesByLabel(1L, 7L);

        assertEquals(1, result.size());
    }
}
