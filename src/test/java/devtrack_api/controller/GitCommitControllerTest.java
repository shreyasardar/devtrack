
package devtrack_api.controller;

import devtrack_api.dto.GitCommitRequest;
import devtrack_api.dto.GitCommitResponse;
import devtrack_api.service.GitCommitService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GitCommitController.class)
@Import(IssueControllerTest.TestConfig.class)
class GitCommitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GitCommitService gitCommitService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @WithMockUser(roles = "DEVELOPER")
    void linkCommitShouldReturnCreated() throws Exception {

        GitCommitRequest request = new GitCommitRequest();
        request.setCommitHash("abc123def456");
        request.setMessage("Fix login bug");
        request.setAuthorName("Test User");
        request.setAuthorEmail("test@example.com");

        GitCommitResponse response = new GitCommitResponse(
                1L,
                "abc123def456",
                "Fix login bug",
                "Test User",
                "test@example.com",
                "https://github.com/test/repo/commit/abc123def456",
                LocalDateTime.now(),
                1L,
                2L
        );

        when(gitCommitService.linkCommit(
                eq(1L), eq(2L), any(GitCommitRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/projects/1/issues/2/commits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.commitHash")
                        .value("abc123def456"));

        verify(gitCommitService).linkCommit(
                eq(1L), eq(2L), any(GitCommitRequest.class)
        );
    }

    @Test
    void getIssueCommitsShouldReturnOk() throws Exception {

        when(gitCommitService.getIssueCommits(1L, 2L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/projects/1/issues/2/commits"))
                .andExpect(status().isOk());

        verify(gitCommitService).getIssueCommits(1L, 2L);
    }

    @Test
    void getProjectCommitsShouldReturnOk() throws Exception {

        when(gitCommitService.getProjectCommits(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/projects/1/commits"))
                .andExpect(status().isOk());

        verify(gitCommitService).getProjectCommits(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldSyncGitHubCommits() throws Exception {

        when(gitCommitService.syncGitHubCommits(1L))
                .thenReturn(5);

        mockMvc.perform(post("/api/projects/1/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedCount").value(5));

        verify(gitCommitService).syncGitHubCommits(1L);
    }

    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerShouldNotSyncGitHubCommits() throws Exception {

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(post("/api/projects/1/sync"))
        );

        verify(gitCommitService, never())
                .syncGitHubCommits(1L);
    }
}
