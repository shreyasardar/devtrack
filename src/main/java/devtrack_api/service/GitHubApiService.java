
package devtrack_api.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.time.Instant;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubApiService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String githubToken;
    private static final int MAX_PAGES = 5;

    public GitHubApiService(
            ObjectMapper objectMapper,
            @Value("${app.github.token:}") String githubToken) {

        this.objectMapper = objectMapper;
        this.githubToken = githubToken;

        System.out.println(
    "GitHub token loaded: "
    + (githubToken != null && !githubToken.isBlank())
);

        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public List<JsonNode> fetchCommits(String owner, String repo)
            throws IOException, InterruptedException {

        List<JsonNode> allCommits = new ArrayList<>();

        int page = 1;
        int perPage = 100;

        while (page <= MAX_PAGES) {

            String url = "https://api.github.com/repos/"
                    + owner + "/" + repo
                    + "/commits?per_page=" + perPage
                    + "&page=" + page;

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Accept", "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .GET();

            if (githubToken != null && !githubToken.isBlank()) {
                requestBuilder.header(
                        "Authorization",
                        "Bearer " + githubToken.trim()
                );
            }

            HttpResponse<String> response = httpClient.send(
                    requestBuilder.build(),
                    HttpResponse.BodyHandlers.ofString()
            );

            // Read rate-limit information
            String remaining = response.headers()
                    .firstValue("X-RateLimit-Remaining")
                    .orElse("unknown");

            String reset = response.headers()
                    .firstValue("X-RateLimit-Reset")
                    .orElse(null);

            // Authentication failure
            if (response.statusCode() == 401) {
                throw new IllegalStateException(
                        "GitHub authentication failed. Check your token."
                );
            }

            // Rate-limit handling
            if (response.statusCode() == 403
                    || response.statusCode() == 429) {

                String retryAfter = response.headers()
                        .firstValue("Retry-After")
                        .orElse(null);

                if ("0".equals(remaining)) {
                    String resetMessage = "unknown";

                    if (reset != null) {
                        try {
                            resetMessage = Instant.ofEpochSecond(
                                    Long.parseLong(reset)
                            ).toString();
                        } catch (NumberFormatException ignored) {
                            resetMessage = "unknown";
                        }
                    }

                    throw new IllegalStateException(
                            "GitHub API rate limit exceeded. "
                                    + "Remaining requests: " + remaining
                                    + ". Reset time (UTC): " + resetMessage
                                    + ". Retry-After: "
                                    + (retryAfter == null
                                    ? "not provided" : retryAfter + " seconds")
                    );
                }

                throw new IllegalStateException(
                        "GitHub API access forbidden. "
                                + "Check token permissions or secondary rate limits."
                );
            }

            if (response.statusCode() == 404) {
                throw new IllegalStateException(
                        "GitHub repository not found or inaccessible."
                );
            }

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "GitHub API request failed with status: "
                                + response.statusCode()
                );
            }

            JsonNode root = objectMapper.readTree(response.body());

            if (!root.isArray() || root.isEmpty()) {
                break;
            }

            for (JsonNode commit : root) {
                allCommits.add(commit);
            }

            page++;
        }

        return allCommits;
    }
}
