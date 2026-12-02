
package devtrack_api.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GitHubApiServiceTest {

    private GitHubApiService service;
    private HttpClient httpClient;

    @BeforeEach
    void setUp() {
        service = new GitHubApiService(new ObjectMapper(), "");
        httpClient = mock(HttpClient.class);

        ReflectionTestUtils.setField(
                service, "httpClient", httpClient
        );
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> mockResponse(
            int status,
            String body,
            String remaining,
            String reset,
            String retryAfter) {

        HttpResponse<String> response = mock(HttpResponse.class);
        HttpHeaders headers = mock(HttpHeaders.class);

        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
        when(response.headers()).thenReturn(headers);

        when(headers.firstValue("X-RateLimit-Remaining"))
                .thenReturn(Optional.ofNullable(remaining));

        when(headers.firstValue("X-RateLimit-Reset"))
                .thenReturn(Optional.ofNullable(reset));

        when(headers.firstValue("Retry-After"))
                .thenReturn(Optional.ofNullable(retryAfter));

        return response;
    }

    @SuppressWarnings("unchecked")
    private void mockSend(HttpResponse<String> response)
            throws Exception {

        doReturn(response).when(httpClient).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );
    }

    @Test
    void fetchCommitsShouldReturnCommits() throws Exception {
        HttpResponse<String> first = mockResponse(
                200, "[{\"sha\":\"abc123\"}]", "50", null, null
        );

        HttpResponse<String> second = mockResponse(
                200, "[]", "50", null, null
        );

        doReturn(first, second).when(httpClient).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        List<JsonNode> result =
                service.fetchCommits("owner", "repo");

        assertEquals(1, result.size());
        assertEquals("abc123", result.get(0).get("sha").asString());

        verify(httpClient, times(2)).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );
    }

    @Test
    void fetchCommitsShouldStopWhenResponseIsEmpty()
            throws Exception {

        mockSend(mockResponse(200, "[]", "50", null, null));

        List<JsonNode> result =
                service.fetchCommits("owner", "repo");

        assertTrue(result.isEmpty());

        verify(httpClient, times(1)).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );
    }

    @Test
    void fetchCommitsShouldStopWhenResponseIsNotArray()
            throws Exception {

        mockSend(mockResponse(200, "{}", "50", null, null));

        List<JsonNode> result =
                service.fetchCommits("owner", "repo");

        assertTrue(result.isEmpty());
    }

    @Test
    void fetchCommitsShouldThrowForUnauthorized()
            throws Exception {

        mockSend(mockResponse(401, "{}", "50", null, null));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );

        assertTrue(exception.getMessage().contains(
                "GitHub authentication failed"
        ));
    }

    @Test
    void fetchCommitsShouldThrowForNotFound()
            throws Exception {

        mockSend(mockResponse(404, "{}", "50", null, null));

        assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );
    }

    @Test
    void fetchCommitsShouldThrowForOtherHttpErrors()
            throws Exception {

        mockSend(mockResponse(500, "{}", "50", null, null));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );

        assertTrue(exception.getMessage().contains("500"));
    }

    @Test
    void fetchCommitsShouldHandleRateLimit()
            throws Exception {

        mockSend(mockResponse(403, "{}", "0", "invalid", "30"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );

        assertTrue(exception.getMessage().contains(
                "rate limit exceeded"
        ));
        assertTrue(exception.getMessage().contains("30 seconds"));
    }

    @Test
    void fetchCommitsShouldHandleRateLimitWithValidReset()
            throws Exception {

        mockSend(mockResponse(
                403, "{}", "0", "1760000000", null
        ));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );

        assertTrue(exception.getMessage().contains(
                "rate limit exceeded"
        ));
        assertTrue(exception.getMessage().contains("2025"));
    }

    @Test
    void fetchCommitsShouldHandleForbiddenWithoutRateLimit()
            throws Exception {

        mockSend(mockResponse(403, "{}", "10", null, null));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );

        assertTrue(exception.getMessage().contains(
                "access forbidden"
        ));
    }

    @Test
    void fetchCommitsShouldHandle429RateLimit()
            throws Exception {

        mockSend(mockResponse(429, "{}", "0", null, null));

        assertThrows(
                IllegalStateException.class,
                () -> service.fetchCommits("owner", "repo")
        );
    }

    @Test
    void fetchCommitsShouldHandleMultiplePages()
            throws Exception {

        HttpResponse<String> first = mockResponse(
                200, "[{\"sha\":\"one\"}]", "50", null, null
        );

        HttpResponse<String> second = mockResponse(
                200, "[{\"sha\":\"two\"}]", "50", null, null
        );

        HttpResponse<String> third = mockResponse(
                200, "[]", "50", null, null
        );

        doReturn(first, second, third).when(httpClient).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );

        List<JsonNode> result =
                service.fetchCommits("owner", "repo");

        assertEquals(2, result.size());
        assertEquals("one", result.get(0).get("sha").asString());
        assertEquals("two", result.get(1).get("sha").asString());

        verify(httpClient, times(3)).send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        );
    }
}
