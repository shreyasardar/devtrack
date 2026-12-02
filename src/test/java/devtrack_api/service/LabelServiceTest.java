
package devtrack_api.service;

import devtrack_api.dto.LabelRequest;
import devtrack_api.entity.Label;
import devtrack_api.entity.Project;
import devtrack_api.exception.ResourceNotFoundException;
import devtrack_api.repository.LabelRepository;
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
class LabelServiceTest {

    @Mock
    private LabelRepository labelRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private LabelService labelService;

    private Project createProject() {
        Project project = new Project();
        ReflectionTestUtils.setField(project, "id", 1L);
        return project;
    }

    private Label createLabel() {
        Label label = new Label();
        ReflectionTestUtils.setField(label, "id", 2L);
        label.setName("Bug");
        label.setDescription("Bug issue");
        label.setColor("#ff0000");
        label.setProject(createProject());
        return label;
    }

    private LabelRequest createRequest() {
        LabelRequest request = new LabelRequest();
        request.setName(" Bug ");
        request.setDescription("Bug issue");
        request.setColor("#ff0000");
        return request;
    }

    @Test
    void createLabelShouldSaveLabel() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));

        when(labelRepository.existsByNameIgnoreCaseAndProjectId("Bug", 1L))
                .thenReturn(false);

        when(labelRepository.save(any(Label.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = labelService.createLabel(1L, createRequest());

        assertEquals("Bug", result.getName());

        verify(labelRepository).save(any(Label.class));
    }

    @Test
    void createLabelShouldRejectDuplicateName() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));

        when(labelRepository.existsByNameIgnoreCaseAndProjectId("Bug", 1L))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> labelService.createLabel(1L, createRequest())
        );

        verify(labelRepository, never()).save(any());
    }

    @Test
    void createLabelShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> labelService.createLabel(1L, createRequest())
        );
    }

    @Test
    void getProjectLabelsShouldReturnLabels() {
        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(createProject()));

        when(labelRepository.findByProjectId(1L))
                .thenReturn(List.of(createLabel()));

        var result = labelService.getProjectLabels(1L);

        assertEquals(1, result.size());
        assertEquals("Bug", result.get(0).getName());
    }

    @Test
    void getProjectLabelsShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> labelService.getProjectLabels(99L)
        );
    }

    @Test
    void deleteLabelShouldDeleteLabel() {
        Label label = createLabel();

        when(labelRepository.findByIdAndProjectId(2L, 1L))
                .thenReturn(Optional.of(label));

        labelService.deleteLabel(1L, 2L);

        verify(labelRepository).delete(label);
    }

    @Test
    void deleteLabelShouldThrowWhenMissing() {
        when(labelRepository.findByIdAndProjectId(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> labelService.deleteLabel(1L, 99L)
        );

        verify(labelRepository, never()).delete(any());
    }
}
