
package devtrack_api.controller;

import devtrack_api.dto.ActivityResponse;
import devtrack_api.service.ActivityService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ActivityController.class)
@Import(IssueControllerTest.TestConfig.class)
class ActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ActivityService activityService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getIssueActivitiesShouldReturnOk() throws Exception {

        ActivityResponse response = new ActivityResponse(
                1L,
                "ISSUE_CREATED",
                "Issue was created",
                2L,
                1L,
                "Test User",
                LocalDateTime.now()
        );

        when(activityService.getIssueActivities(2L))
                .thenReturn(Collections.singletonList(response));

        mockMvc.perform(get(
                        "/api/projects/1/issues/2/activities"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].action")
                        .value("ISSUE_CREATED"))
                .andExpect(jsonPath("$[0].userName")
                        .value("Test User"));

        verify(activityService).getIssueActivities(2L);
    }
}
