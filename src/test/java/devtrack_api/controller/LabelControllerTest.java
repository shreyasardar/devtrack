
package devtrack_api.controller;

import devtrack_api.dto.LabelRequest;
import devtrack_api.dto.LabelResponse;
import devtrack_api.service.LabelService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import jakarta.servlet.ServletException;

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

@WebMvcTest(LabelController.class)
@Import(IssueControllerTest.TestConfig.class)
class LabelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LabelService labelService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    // ADMIN CAN CREATE LABEL
    @Test
    @WithMockUser(roles = "ADMIN")
    void createLabelShouldReturnCreated() throws Exception {

        LabelRequest request = new LabelRequest();
        request.setName("Bug");
        request.setDescription("Bug-related issues");
        request.setColor("#FF5733");

        LabelResponse response = new LabelResponse(
                1L,
                "Bug",
                "Bug-related issues",
                "#FF5733",
                1L
        );

        when(labelService.createLabel(
                eq(1L), any(LabelRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/projects/1/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Bug"));

        verify(labelService).createLabel(
                eq(1L), any(LabelRequest.class)
        );
    }

    // DEVELOPER CANNOT CREATE LABEL
    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerCannotCreateLabel() throws Exception {

        LabelRequest request = new LabelRequest();
        request.setName("Bug");
        request.setDescription("Bug-related issues");
        request.setColor("#FF5733");

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(post("/api/projects/1/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
        );

        verify(labelService, never())
                .createLabel(eq(1L), any(LabelRequest.class));
    }

    // DEVELOPER CAN VIEW LABELS
    @Test
    @WithMockUser(roles = "DEVELOPER")
    void getProjectLabelsShouldReturnOk() throws Exception {

        LabelResponse response = new LabelResponse(
                1L,
                "Bug",
                "Bug-related issues",
                "#FF5733",
                1L
        );

        when(labelService.getProjectLabels(1L))
                .thenReturn(java.util.Collections.singletonList(response));

        mockMvc.perform(get("/api/projects/1/labels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bug"));

        verify(labelService).getProjectLabels(1L);
    }

    // ADMIN CAN DELETE LABEL
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteLabelShouldReturnNoContent() throws Exception {

        doNothing().when(labelService).deleteLabel(1L, 1L);

        mockMvc.perform(delete("/api/projects/1/labels/1"))
                .andExpect(status().isNoContent());

        verify(labelService).deleteLabel(1L, 1L);
    }

    // DEVELOPER CANNOT DELETE LABEL
    @Test
    @WithMockUser(roles = "DEVELOPER")
    void developerCannotDeleteLabel() throws Exception {

        assertThrows(
                ServletException.class,
                () -> mockMvc.perform(delete("/api/projects/1/labels/1"))
        );

        verify(labelService, never())
                .deleteLabel(1L, 1L);
    }

    // EMPTY LABEL NAME VALIDATION
    @Test
    void createLabelWithEmptyNameShouldReturnBadRequest() throws Exception {

        LabelRequest request = new LabelRequest();
        request.setName("");
        request.setDescription("Invalid label");
        request.setColor("#FF5733");

        mockMvc.perform(post("/api/projects/1/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(labelService, never())
                .createLabel(eq(1L), any(LabelRequest.class));
    }

    // LONG LABEL NAME VALIDATION
    @Test
    void createLabelWithLongNameShouldReturnBadRequest() throws Exception {

        LabelRequest request = new LabelRequest();
        request.setName("A".repeat(51));
        request.setDescription("Testing label name length");
        request.setColor("#FF5733");

        mockMvc.perform(post("/api/projects/1/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(labelService, never())
                .createLabel(eq(1L), any(LabelRequest.class));
    }

    // INVALID COLOR VALIDATION
    @Test
    void createLabelWithInvalidColorShouldReturnBadRequest() throws Exception {

        LabelRequest request = new LabelRequest();
        request.setName("Bug");
        request.setDescription("Invalid color test");
        request.setColor("red");

        mockMvc.perform(post("/api/projects/1/labels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(labelService, never())
                .createLabel(eq(1L), any(LabelRequest.class));
    }
}
