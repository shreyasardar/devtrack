package devtrack_api.controller;

import jakarta.servlet.ServletException;

import static org.junit.jupiter.api.Assertions.assertThrows;

import devtrack_api.controller.IssueController;
import devtrack_api.dto.AssignIssueRequest;
import devtrack_api.dto.IssueRequest;
import devtrack_api.dto.IssueResponse;
import devtrack_api.dto.StatusUpdateRequest;
import devtrack_api.enums.IssuePriority;
import devtrack_api.enums.IssueStatus;
import devtrack_api.service.IssueService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import jakarta.servlet.ServletException;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(IssueController.class)
@Import(IssueControllerTest.TestConfig.class)
class IssueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssueService issueService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @TestConfiguration
    @EnableMethodSecurity
    static class TestConfig {
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getProjectIssuesShouldReturnOk() throws Exception {

        when(issueService.getProjectIssues(
                1L, null, null, null, 0, 10, "createdAt", "desc"
        )).thenReturn(Page.empty());

        mockMvc.perform(get("/api/projects/1/issues"))
                .andExpect(status().isOk());

        verify(issueService).getProjectIssues(
                1L, null, null, null, 0, 10, "createdAt", "desc"
        );
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getIssueByIdShouldReturnOk() throws Exception {

        IssueResponse response = new IssueResponse(
                2L,
                "Test Issue",
                "Test issue description",
                IssueStatus.OPEN,
                IssuePriority.HIGH,
                1L,
                null,
                null,
                LocalDateTime.now(),
                Collections.emptyList()
        );

        when(issueService.getIssueById(1L, 2L))
                .thenReturn(response);

        mockMvc.perform(get("/api/projects/1/issues/2"))
                .andExpect(status().isOk());

        verify(issueService).getIssueById(1L, 2L);
    }

    @Test
@WithMockUser(roles = "ADMIN")
void createIssueShouldReturnCreated() throws Exception {

    IssueRequest request = new IssueRequest();
    request.setTitle("Test Issue");
    request.setDescription("Testing issue creation");
    request.setPriority(IssuePriority.HIGH);

    IssueResponse response = new IssueResponse(
            3L,
            "Test Issue",
            "Testing issue creation",
            IssueStatus.OPEN,
            IssuePriority.HIGH,
            1L,
            null,
            null,
            LocalDateTime.now(),
            Collections.emptyList()
    );

    when(issueService.createIssue(eq(1L), any(IssueRequest.class)))
            .thenReturn(response);

    mockMvc.perform(post("/api/projects/1/issues")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isCreated());

    verify(issueService).createIssue(eq(1L), any(IssueRequest.class));
}


@Test
@WithMockUser(roles = "ADMIN")
void adminShouldAssignIssue() throws Exception {

    AssignIssueRequest request = new AssignIssueRequest();
    request.setUserId(2L);

    IssueResponse response = new IssueResponse(
            2L,
            "Test Issue",
            "Test issue description",
            IssueStatus.OPEN,
            IssuePriority.HIGH,
            1L,
            2L,
            "Test User",
            LocalDateTime.now(),
            Collections.emptyList()
    );

    when(issueService.assignIssue(1L, 2L, 2L))
            .thenReturn(response);

    mockMvc.perform(patch("/api/projects/1/issues/2/assign")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isOk());

    verify(issueService).assignIssue(1L, 2L, 2L);
}

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldDeleteIssue() throws Exception {

        doNothing().when(issueService).deleteIssue(1L, 2L);

        mockMvc.perform(delete("/api/projects/1/issues/2"))
                .andExpect(status().isNoContent());

        verify(issueService).deleteIssue(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerShouldNotDeleteIssue() {

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(delete("/api/projects/1/issues/2"))
        );

        verify(issueService, never())
                .deleteIssue(anyLong(), anyLong());
    }

@Test
@WithMockUser(roles = "ADMIN")
void updateIssueShouldReturnOk() throws Exception {

    IssueRequest request = new IssueRequest();
    request.setTitle("Updated Test Issue");
    request.setDescription("Updated issue description");
    request.setPriority(IssuePriority.CRITICAL);

    IssueResponse response = new IssueResponse(
            2L,
            "Updated Test Issue",
            "Updated issue description",
            IssueStatus.OPEN,
            IssuePriority.CRITICAL,
            1L,
            null,
            null,
            LocalDateTime.now(),
            Collections.emptyList()
    );

    when(issueService.updateIssue(
            eq(1L), eq(2L), any(IssueRequest.class)
    )).thenReturn(response);

    mockMvc.perform(put("/api/projects/1/issues/2")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isOk());

    verify(issueService).updateIssue(
            eq(1L), eq(2L), any(IssueRequest.class)
    );
}


@Test
@WithMockUser(roles = "ADMIN")
void assignLabelShouldReturnOk() throws Exception {

    IssueResponse response = new IssueResponse(
            2L,
            "Test Issue",
            "Test issue description",
            IssueStatus.OPEN,
            IssuePriority.HIGH,
            1L,
            null,
            null,
            LocalDateTime.now(),
            Collections.emptyList()
    );

    when(issueService.assignLabel(1L, 2L, 3L))
            .thenReturn(response);

    mockMvc.perform(post("/api/projects/1/issues/2/labels/3"))
            .andExpect(status().isOk());

    verify(issueService).assignLabel(1L, 2L, 3L);
}

@Test
@WithMockUser(roles = "ADMIN")
void removeLabelShouldReturnOk() throws Exception {

    IssueResponse response = new IssueResponse(
            2L,
            "Test Issue",
            "Test issue description",
            IssueStatus.OPEN,
            IssuePriority.HIGH,
            1L,
            null,
            null,
            LocalDateTime.now(),
            Collections.emptyList()
    );

    when(issueService.removeLabel(1L, 2L, 3L))
            .thenReturn(response);

    mockMvc.perform(delete("/api/projects/1/issues/2/labels/3"))
            .andExpect(status().isOk());

    verify(issueService).removeLabel(1L, 2L, 3L);
}

@Test
@WithMockUser(roles = "ADMIN")
void getIssuesByLabelShouldReturnOk() throws Exception {

    when(issueService.getIssuesByLabel(1L, 3L))
            .thenReturn(Collections.emptyList());

    mockMvc.perform(get("/api/projects/1/issues/by-label/3"))
            .andExpect(status().isOk());

    verify(issueService).getIssuesByLabel(1L, 3L);
}


@Test
@WithMockUser(roles = "ADMIN")
void createIssueWithEmptyTitleShouldReturnBadRequest() throws Exception {

    IssueRequest request = new IssueRequest();
    request.setTitle("");
    request.setDescription("Invalid issue");
    request.setPriority(IssuePriority.HIGH);

    mockMvc.perform(post("/api/projects/1/issues")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isBadRequest());

    verify(issueService, never())
            .createIssue(anyLong(), any(IssueRequest.class));
}

@Test
@WithMockUser(roles = "ADMIN")
void createIssueWithoutPriorityShouldReturnBadRequest() throws Exception {

    IssueRequest request = new IssueRequest();
    request.setTitle("Test Issue");
    request.setDescription("Issue without priority");
    request.setPriority(null);

    mockMvc.perform(post("/api/projects/1/issues")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isBadRequest());

    verify(issueService, never())
            .createIssue(anyLong(), any(IssueRequest.class));
}
@Test
@WithMockUser(roles = "ADMIN")
void createIssueWithLongTitleShouldReturnBadRequest() throws Exception {

    IssueRequest request = new IssueRequest();
    request.setTitle("A".repeat(201));
    request.setDescription("Testing title length validation");
    request.setPriority(IssuePriority.HIGH);

    mockMvc.perform(post("/api/projects/1/issues")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isBadRequest());

    verify(issueService, never())
            .createIssue(anyLong(), any(IssueRequest.class));
}

}
