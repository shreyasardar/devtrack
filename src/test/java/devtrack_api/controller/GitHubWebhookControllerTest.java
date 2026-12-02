
package devtrack_api.controller;

import devtrack_api.entity.WebhookDelivery;
import devtrack_api.repository.WebhookDeliveryRepository;
import devtrack_api.service.GitCommitService;
import devtrack_api.service.JwtService;
import devtrack_api.service.CustomUserDetailsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = GitHubWebhookController.class,
        properties = "app.github.webhook-secret=test-secret"
)
@Import(IssueControllerTest.TestConfig.class)
class GitHubWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GitCommitService gitCommitService;

    @MockitoBean
    private WebhookDeliveryRepository deliveryRepository;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private final String secret = "test-secret";

    private final String payload =
            "{\"ref\":\"refs/heads/main\",\"commits\":[]}";

    private String generateSignature(String body) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(key);

        byte[] digest = mac.doFinal(
                body.getBytes(StandardCharsets.UTF_8)
        );

        return "sha256=" + HexFormat.of().formatHex(digest);
    }

    @Test
    void invalidSignatureShouldReturnUnauthorized() throws Exception {

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=invalid")
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-1")
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Invalid webhook signature"));

        verifyNoInteractions(gitCommitService, deliveryRepository);
    }

    @Test
    void missingDeliveryIdShouldReturnBadRequest() throws Exception {

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "push")
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Missing GitHub delivery ID"));

        verifyNoInteractions(gitCommitService, deliveryRepository);
    }

    @Test
    void duplicateDeliveryShouldBeIgnored() throws Exception {

        when(deliveryRepository.existsByDeliveryId("delivery-1"))
                .thenReturn(true);

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-1")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Duplicate delivery ignored"));

        verify(gitCommitService, never())
                .syncGitHubCommits(any());

        verify(deliveryRepository, never())
                .saveAndFlush(any(WebhookDelivery.class));
    }

    @Test
    void validPushEventShouldSyncCommits() throws Exception {

        when(deliveryRepository.existsByDeliveryId("delivery-2"))
                .thenReturn(false);

        when(gitCommitService.syncGitHubCommits(1L))
                .thenReturn(3);

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-2")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("GitHub event processed successfully"))
                .andExpect(jsonPath("$.event").value("push"))
                .andExpect(jsonPath("$.importedCount").value(3));

        verify(gitCommitService).syncGitHubCommits(1L);

        verify(deliveryRepository)
                .saveAndFlush(any(WebhookDelivery.class));
    }

    @Test
    void pingEventShouldNotSyncCommits() throws Exception {

        when(deliveryRepository.existsByDeliveryId("delivery-3"))
                .thenReturn(false);

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "ping")
                        .header("X-GitHub-Delivery", "delivery-3")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event").value("ping"))
                .andExpect(jsonPath("$.importedCount").value(0));

        verify(gitCommitService, never())
                .syncGitHubCommits(any());

        verify(deliveryRepository)
                .saveAndFlush(any(WebhookDelivery.class));
    }

    @Test
    void unsupportedEventShouldBeIgnored() throws Exception {

        when(deliveryRepository.existsByDeliveryId("delivery-4"))
                .thenReturn(false);

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "issues")
                        .header("X-GitHub-Delivery", "delivery-4")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.event").value("issues"))
                .andExpect(jsonPath("$.importedCount").value(0));

        verify(gitCommitService, never())
                .syncGitHubCommits(any());

        verify(deliveryRepository)
                .saveAndFlush(any(WebhookDelivery.class));
    }

    @Test
    void concurrentDuplicateDeliveryShouldBeIgnored() throws Exception {

        when(deliveryRepository.existsByDeliveryId("delivery-5"))
                .thenReturn(false);

        when(gitCommitService.syncGitHubCommits(1L))
                .thenReturn(2);

        when(deliveryRepository.saveAndFlush(any(WebhookDelivery.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate delivery"
                ));

        mockMvc.perform(post("/api/webhooks/github/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(
                                "X-Hub-Signature-256",
                                generateSignature(payload)
                        )
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-5")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Duplicate delivery ignored"));
    }
}
