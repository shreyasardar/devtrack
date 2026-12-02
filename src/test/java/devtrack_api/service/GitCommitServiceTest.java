
package devtrack_api.service;

import devtrack_api.dto.GitCommitRequest;
import devtrack_api.entity.GitCommit;
import devtrack_api.entity.Issue;
import devtrack_api.entity.Project;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.GitCommitRepository;
import devtrack_api.repository.IssueRepository;
import devtrack_api.repository.ProjectRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GitCommitServiceTest {

    @Mock private GitCommitRepository gitCommitRepository;
    @Mock private IssueRepository issueRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private GitHubApiService gitHubApiService;

    @InjectMocks
    private GitCommitService gitCommitService;

    private Project createProject() {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);
        project.setGithubOwner("shreyasardar");
        project.setGithubRepo("devtrack");
        return project;
    }

    private Issue createIssue() {
        Issue issue = new Issue();
        ReflectionTestUtils.setField(issue, "id", 2L);
        issue.setProject(createProject());
        return issue;
    }

    private GitCommitRequest createRequest() {
        GitCommitRequest request = new GitCommitRequest();
        request.setCommitHash("abc123");
        request.setMessage("Fix login bug");
        request.setAuthorName("Test User");
        request.setAuthorEmail("test@example.com");
        return request;
    }

    @Test
    void linkCommitShouldSaveCommit() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));
        when(gitCommitRepository.existsByProjectIdAndCommitHash(1L, "abc123"))
                .thenReturn(false);
        when(gitCommitRepository.save(any(GitCommit.class)))
                .thenAnswer(invocation -> {
                    GitCommit commit = invocation.getArgument(0);
                    ReflectionTestUtils.setField(commit, "id", 3L);
                    return commit;
                });

        var result = gitCommitService.linkCommit(1L, 2L, createRequest());

        assertNotNull(result);
        verify(gitCommitRepository).save(any(GitCommit.class));
    }

    @Test
    void linkCommitShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> gitCommitService.linkCommit(1L, 2L, createRequest()));
    }

    @Test
    void linkCommitShouldThrowWhenIssueMissing() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));
        when(issueRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> gitCommitService.linkCommit(1L, 2L, createRequest()));
    }

    @Test
    void linkCommitShouldRejectIssueFromAnotherProject() {
        Project anotherProject = new Project();
        ReflectionTestUtils.setField(anotherProject, "id", 99L);

        Issue issue = new Issue();
        ReflectionTestUtils.setField(issue, "id", 2L);
        issue.setProject(anotherProject);

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        assertThrows(IllegalArgumentException.class,
                () -> gitCommitService.linkCommit(1L, 2L, createRequest()));
    }

    @Test
    void linkCommitShouldRejectProjectWithoutGitHubRepository() {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));

        assertThrows(IllegalArgumentException.class,
                () -> gitCommitService.linkCommit(1L, 2L, createRequest()));
    }

    @Test
    void linkCommitShouldRejectDuplicateCommit() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));
        when(gitCommitRepository.existsByProjectIdAndCommitHash(1L, "abc123"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> gitCommitService.linkCommit(1L, 2L, createRequest()));

        verify(gitCommitRepository, never()).save(any());
    }

    @Test
    void syncGitHubCommitsShouldReturnZeroWhenNoCommitsExist()
            throws Exception {

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));
        when(gitHubApiService.fetchCommits("shreyasardar", "devtrack"))
                .thenReturn(Collections.emptyList());

        int result = gitCommitService.syncGitHubCommits(1L);

        assertEquals(0, result);
        verify(gitHubApiService).fetchCommits("shreyasardar", "devtrack");
    }

    @Test
    void syncGitHubCommitsShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> gitCommitService.syncGitHubCommits(99L));
    }

    @Test
    void syncGitHubCommitsShouldRejectUnlinkedProject() {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        assertThrows(IllegalArgumentException.class,
                () -> gitCommitService.syncGitHubCommits(1L));

        verifyNoInteractions(gitHubApiService);
    }

    @Test
    void getIssueCommitsShouldReturnCommits() {
        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(createIssue()));
        when(gitCommitRepository.findByIssueIdOrderByCommittedAtDesc(2L))
                .thenReturn(Collections.emptyList());

        var result = gitCommitService.getIssueCommits(1L, 2L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getIssueCommitsShouldRejectWrongProject() {
        Project anotherProject = new Project();
        ReflectionTestUtils.setField(anotherProject, "id", 99L);

        Issue issue = new Issue();
        ReflectionTestUtils.setField(issue, "id", 2L);
        issue.setProject(anotherProject);

        when(issueRepository.findById(2L))
                .thenReturn(Optional.of(issue));

        assertThrows(IllegalArgumentException.class,
                () -> gitCommitService.getIssueCommits(1L, 2L));
    }

    @Test
    void getProjectCommitsShouldReturnCommits() {
        when(projectRepository.existsById(1L)).thenReturn(true);
        when(gitCommitRepository.findByProjectIdOrderByCommittedAtDesc(1L))
                .thenReturn(Collections.emptyList());

        var result = gitCommitService.getProjectCommits(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getProjectCommitsShouldThrowWhenProjectMissing() {
        when(projectRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> gitCommitService.getProjectCommits(99L));
    }
}
