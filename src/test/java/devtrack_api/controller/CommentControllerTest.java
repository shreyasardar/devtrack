
package devtrack_api.controller;

import devtrack_api.dto.CommentRequest;
import devtrack_api.dto.CommentResponse;
import devtrack_api.service.CommentService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CommentController.class)
@Import(IssueControllerTest.TestConfig.class)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentService commentService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void createCommentShouldReturnCreated() throws Exception {

        CommentRequest request = new CommentRequest();
        request.setContent("This is a test comment");

        CommentResponse response = new CommentResponse(
                1L,
                "This is a test comment",
                2L,
                1L,
                "Test User",
                LocalDateTime.now()
        );

        when(commentService.createComment(
                eq(1L), eq(2L), any(CommentRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/projects/1/issues/2/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new com.fasterxml.jackson.databind.ObjectMapper()
                                .writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(commentService).createComment(
                eq(1L), eq(2L), any(CommentRequest.class)
        );
    }

    @Test
void getIssueCommentsShouldReturnOk() throws Exception {

    CommentResponse response = new CommentResponse(
            1L,
            "This is a test comment",
            2L,
            1L,
            "Test User",
            LocalDateTime.now()
    );

    when(commentService.getIssueComments(1L, 2L))
            .thenReturn(java.util.Collections.singletonList(response));

    mockMvc.perform(get("/api/projects/1/issues/2/comments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].content")
                    .value("This is a test comment"));

    verify(commentService).getIssueComments(1L, 2L);
}

@Test
void updateCommentShouldReturnOk() throws Exception {

    CommentRequest request = new CommentRequest();
    request.setContent("Updated test comment");

    CommentResponse response = new CommentResponse(
            1L,
            "Updated test comment",
            2L,
            1L,
            "Test User",
            LocalDateTime.now()
    );

    when(commentService.updateComment(
            eq(1L), eq(2L), eq(1L), any(CommentRequest.class)
    )).thenReturn(response);

    mockMvc.perform(put("/api/projects/1/issues/2/comments/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content")
                    .value("Updated test comment"));

    verify(commentService).updateComment(
            eq(1L), eq(2L), eq(1L), any(CommentRequest.class)
    );
}

@Test
void deleteCommentShouldReturnNoContent() throws Exception {

    doNothing().when(commentService)
            .deleteComment(1L, 2L, 1L);

    mockMvc.perform(delete("/api/projects/1/issues/2/comments/1"))
            .andExpect(status().isNoContent());

    verify(commentService)
            .deleteComment(1L, 2L, 1L);
}

@Test
void createEmptyCommentShouldReturnBadRequest() throws Exception {

    CommentRequest request = new CommentRequest();
    request.setContent("");

    mockMvc.perform(post("/api/projects/1/issues/2/comments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isBadRequest());

    verify(commentService, never())
            .createComment(
                    eq(1L), eq(2L), any(CommentRequest.class)
            );
}
@Test
void createCommentExceedingLimitShouldReturnBadRequest() throws Exception {

    CommentRequest request = new CommentRequest();
    request.setContent("A".repeat(2001));

    mockMvc.perform(post("/api/projects/1/issues/2/comments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(new com.fasterxml.jackson.databind.ObjectMapper()
                            .writeValueAsString(request)))
            .andExpect(status().isBadRequest());

    verify(commentService, never())
            .createComment(
                    eq(1L), eq(2L), any(CommentRequest.class)
            );
}
}
