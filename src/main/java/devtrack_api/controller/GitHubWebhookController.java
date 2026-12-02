
package devtrack_api.controller;

import devtrack_api.entity.WebhookDelivery;
import devtrack_api.repository.WebhookDeliveryRepository;
import devtrack_api.service.GitCommitService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class GitHubWebhookController {

    private final GitCommitService gitCommitService;
    private final WebhookDeliveryRepository deliveryRepository;
    private final String webhookSecret;

    public GitHubWebhookController(
            GitCommitService gitCommitService,
            WebhookDeliveryRepository deliveryRepository,
            @Value("${app.github.webhook-secret}") String webhookSecret) {

        this.gitCommitService = gitCommitService;
        this.deliveryRepository = deliveryRepository;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/github/{projectId}")
    public ResponseEntity<?> handleGitHubWebhook(
            @PathVariable Long projectId,
            @RequestHeader(value = "X-Hub-Signature-256", required = false)
            String signature,
            @RequestHeader(value = "X-GitHub-Event", required = false)
            String event,
            @RequestHeader(value = "X-GitHub-Delivery", required = false)
            String deliveryId,
            @RequestBody byte[] payload) throws Exception {

        // 1. Verify GitHub signature
        if (!isValidSignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid webhook signature"));
        }

        // 2. Validate delivery ID
        if (deliveryId == null || deliveryId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing GitHub delivery ID"));
        }

        // 3. Check duplicate delivery
        if (deliveryRepository.existsByDeliveryId(deliveryId)) {
            return ResponseEntity.ok(
                    Map.of(
                            "message", "Duplicate delivery ignored",
                            "deliveryId", deliveryId
                    )
            );
        }

        // 4. Process event
        int importedCount = 0;

        if ("push".equals(event)) {
            importedCount = gitCommitService.syncGitHubCommits(projectId);
        } else if (!"ping".equals(event)) {
            // Ignore unsupported events
        }

        // 5. Save delivery after successful processing
        WebhookDelivery delivery = new WebhookDelivery();
        delivery.setDeliveryId(deliveryId);
        delivery.setEvent(event == null ? "unknown" : event);
        delivery.setProjectId(projectId);

        try {
            deliveryRepository.saveAndFlush(delivery);
        } catch (DataIntegrityViolationException exception) {
            // Another request may have saved this delivery concurrently.
            return ResponseEntity.ok(
                    Map.of("message", "Duplicate delivery ignored")
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "GitHub event processed successfully",
                        "event", event == null ? "unknown" : event,
                        "importedCount", importedCount
                )
        );
    }

    private boolean isValidSignature(
            byte[] payload,
            String signature) throws Exception {

        if (signature == null || !signature.startsWith("sha256=")) {
            return false;
        }

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key = new SecretKeySpec(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        mac.init(key);

        byte[] digest = mac.doFinal(payload);

        String expectedSignature =
                "sha256=" + HexFormat.of().formatHex(digest);

        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.US_ASCII),
                signature.getBytes(StandardCharsets.US_ASCII)
        );
    }
}
