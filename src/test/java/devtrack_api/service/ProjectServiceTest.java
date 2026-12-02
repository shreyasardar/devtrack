
package devtrack_api.service;

import devtrack_api.dto.ProjectRequest;
import devtrack_api.dto.GitHubRepositoryRequest;
import devtrack_api.entity.Project;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.ProjectRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    private Project createProject(Long id) {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", id);
        project.setName("DevTrack");
        project.setDescription("Issue tracking platform");
        return project;
    }

    @Test
    void createProjectShouldSaveProject() {
        ProjectRequest request = new ProjectRequest();
        request.setName("DevTrack");
        request.setDescription("Issue tracking platform");

        Project saved = createProject(1L);

        when(projectRepository.save(any(Project.class)))
                .thenReturn(saved);

        var result = projectService.createProject(request);

        assertNotNull(result);
        assertEquals("DevTrack", result.getName());

        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void getAllProjectsShouldReturnProjects() {
        when(projectRepository.findAll())
                .thenReturn(List.of(
                        createProject(1L),
                        createProject(2L)
                ));

        var result = projectService.getAllProjects();

        assertEquals(2, result.size());

        verify(projectRepository).findAll();
    }

    @Test
    void getProjectByIdShouldReturnProject() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject(1L)));

        var result = projectService.getProjectById(1L);

        assertEquals("DevTrack", result.getName());
    }

    @Test
    void getProjectByIdShouldThrowWhenMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.getProjectById(99L)
        );
    }

    @Test
    void updateProjectShouldUpdateDetails() {
        Project project = createProject(1L);

        ProjectRequest request = new ProjectRequest();
        request.setName("Updated DevTrack");
        request.setDescription("Updated description");

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = projectService.updateProject(1L, request);

        assertEquals("Updated DevTrack", result.getName());
        assertEquals("Updated description", result.getDescription());
    }

    @Test
    void updateProjectShouldThrowWhenMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        ProjectRequest request = new ProjectRequest();

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.updateProject(99L, request)
        );

        verify(projectRepository, never()).save(any());
    }

    @Test
    void deleteProjectShouldDeleteExistingProject() {
        Project project = createProject(1L);

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(project);
    }

    @Test
    void deleteProjectShouldThrowWhenMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.deleteProject(99L)
        );

        verify(projectRepository, never()).delete(any());
    }

    @Test
    void linkGitHubRepositoryShouldSaveRepositoryDetails() {
        Project project = createProject(1L);

        GitHubRepositoryRequest request = new GitHubRepositoryRequest();
        request.setGithubOwner("  shreyasardar  ");
        request.setGithubRepo("  devtrack  ");
        request.setGithubDefaultBranch("  main  ");

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = projectService.linkGitHubRepository(1L, request);

        assertEquals("shreyasardar", result.getGithubOwner());
        assertEquals("devtrack", result.getGithubRepo());
        assertEquals("main", result.getGithubDefaultBranch());

        assertEquals(
                "https://github.com/shreyasardar/devtrack",
                result.getGithubUrl()
        );
    }

    @Test
    void linkGitHubRepositoryShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        GitHubRepositoryRequest request = new GitHubRepositoryRequest();

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.linkGitHubRepository(99L, request)
        );
    }
}
