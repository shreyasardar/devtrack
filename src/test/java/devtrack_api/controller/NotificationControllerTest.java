
package devtrack_api.controller;

import devtrack_api.dto.NotificationResponse;
import devtrack_api.service.NotificationService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(IssueControllerTest.TestConfig.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getMyNotificationsShouldReturnOk() throws Exception {

        NotificationResponse response = new NotificationResponse(
                1L,
                "You have been assigned an issue",
                false,
                1L,
                LocalDateTime.now()
        );

        when(notificationService.getMyNotifications())
                .thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message")
                        .value("You have been assigned an issue"));

        verify(notificationService).getMyNotifications();
    }

    @Test
    void getUnreadNotificationsShouldReturnOk() throws Exception {

        NotificationResponse response = new NotificationResponse(
                1L,
                "New issue assigned",
                false,
                1L,
                LocalDateTime.now()
        );

        when(notificationService.getUnreadNotifications())
                .thenReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/notifications/unread"))
                .andExpect(status().isOk());

        verify(notificationService).getUnreadNotifications();
    }

    @Test
    void markNotificationAsReadShouldReturnOk() throws Exception {

        NotificationResponse response = new NotificationResponse(
                1L,
                "Issue assigned",
                true,
                1L,
                LocalDateTime.now()
        );

        when(notificationService.markAsRead(1L))
                .thenReturn(response);

        mockMvc.perform(patch("/api/notifications/1/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        verify(notificationService).markAsRead(1L);
    }

    @Test
    void getUnreadCountShouldReturnOk() throws Exception {

        when(notificationService.getUnreadCount())
                .thenReturn(5L);

        mockMvc.perform(get("/api/notifications/unread/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(5));

        verify(notificationService).getUnreadCount();
    }
}
