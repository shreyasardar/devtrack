
package devtrack_api.controller;

import devtrack_api.dto.ProjectRequest;
import devtrack_api.dto.ProjectResponse;
import devtrack_api.service.ProjectService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
@Import(ProjectControllerTest.TestConfig.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @TestConfiguration
    @EnableMethodSecurity
    static class TestConfig {

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllProjectsShouldReturnOk() throws Exception {

        when(projectService.getAllProjects())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(projectService).getAllProjects();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProjectShouldReturnCreated() throws Exception {

        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");
        request.setDescription("Project created for testing");

        ProjectResponse response = new ProjectResponse();

        when(projectService.createProject(any(ProjectRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(projectService).createProject(any(ProjectRequest.class));
    }

    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerShouldNotCreateProject() throws Exception {

        ProjectRequest request = new ProjectRequest();
        request.setName("Unauthorized Project");
        request.setDescription("Should not be created");

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
        );

        verify(projectService, never())
                .createProject(any(ProjectRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteProjectShouldReturnNoContent() throws Exception {

        doNothing().when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/api/projects/1"))
                .andExpect(status().isNoContent());

        verify(projectService).deleteProject(1L);
    }

    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerShouldNotDeleteProject() throws Exception {

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(delete("/api/projects/1"))
        );

        verify(projectService, never())
                .deleteProject(anyLong());
    }
}
