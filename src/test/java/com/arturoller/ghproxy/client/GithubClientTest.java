package com.arturoller.ghproxy.client;

import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.model.RepositoryDetails;
import com.arturoller.ghproxy.repository.LocalGithubRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(
        name = "github",
        filesUnderClasspath = "wiremock/github",
        baseUrlProperties = "github.api.url"
))
@ActiveProfiles("test")
class GithubClientTest {
    private static final String OWNER = "octocat";
    private static final String REPO = "Hello-World";
    private static final String REPO_URL = "/repos/" + OWNER + "/" + REPO;
    private static final int MAX_ATTEMPTS = 3;

    @InjectWireMock("github")
    WireMockServer wireMockServer;

    @Autowired
    GithubClient githubClient;

    @Autowired
    LocalGithubRepository localGithubRepository;

    @Autowired
    CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void resetWireMockServer() {
        wireMockServer.resetAll();
        localGithubRepository.deleteAll();
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(CircuitBreaker::reset);
    }

    @Test
    void getRepo_GithubReturns200_ReturnsRepositoryWithoutRetry() {
        // given
        wireMockServer.stubFor(get(urlEqualTo(REPO_URL))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("repos/octocat-hello-world.json")));

        // when
        GithubRepoResponse result = githubClient.getRepo("octocat", "Hello-World");

        // then
        assertAll(
                () -> assertEquals("octocat/Hello-World", result.fullName()),
                () -> assertEquals("My first repository on GitHub!", result.description()),
                () -> assertEquals("https://github.com/octocat/Hello-World.git", result.cloneUrl()),
                () -> assertEquals(4089, result.stars()),
                () -> assertEquals("2011-01-26T19:01:12Z", result.createdAt())
        );
        wireMockServer.verify(1, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    @Test
    void getRepo_GithubReturns503ThenSuccess_RetriesAndReturnRepository() {
        // given
        stubResponsesInOrder(
                serviceUnavailable(),
                okRepository()
        );

        // when
        GithubRepoResponse result = githubClient.getRepo(OWNER, REPO);

        // then
        assertEquals("octocat/Hello-World", result.fullName());
        wireMockServer.verify(2, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    @Test
    void getRepo_GithubFailsTwiceAndLastAttemptSucceeds_ReturnsRepository() {
        // given
        stubResponsesInOrder(
                aResponse().withStatus(502),
                aResponse().withStatus(504),
                okRepository()
        );

        // when
        GithubRepoResponse result = githubClient.getRepo(OWNER, REPO);

        // then
        assertEquals("octocat/Hello-World", result.fullName());
        wireMockServer.verify(MAX_ATTEMPTS, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    @Test
    void getRepo_GithubAlwaysReturns503AndNoLocalCopy_RetriesMaxAttemptsAndThrows() {
        // given
        wireMockServer.stubFor(get(urlEqualTo(REPO_URL)).willReturn(serviceUnavailable()));

        // when
        RepositoryNotFoundException exception = assertThrows(RepositoryNotFoundException.class, () -> githubClient.getRepo(OWNER, REPO));

        // then
        assertEquals("Repository not found locally: octocat/Hello-World", exception.getMessage());
        wireMockServer.verify(MAX_ATTEMPTS, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    @Test
    void getRepo_GithubAlwaysReturns503AndLocalCopyExists_ReturnsRepositoryFromFallback() {
        // given
        localGithubRepository.save(RepositoryDetails.from(new GithubRepoResponse(
                "octocat/Hello-World",
                "Local copy",
                "https://github.com/octocat/Hello-World.git",
                42,
                "2011-01-26T19:01:12Z"
        )));
        wireMockServer.stubFor(get(urlEqualTo(REPO_URL)).willReturn(serviceUnavailable()));

        // when
        GithubRepoResponse result = githubClient.getRepo(OWNER, REPO);

        // then
        assertAll(
                () -> assertEquals("octocat/Hello-World", result.fullName()),
                () -> assertEquals("Local copy", result.description()),
                () -> assertEquals(42, result.stars())
        );
        wireMockServer.verify(MAX_ATTEMPTS, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    @Test
    void getRepo_GithubReturns404_DoesNotRetryAndThrowsNotFound() {
        // given
        wireMockServer.stubFor(get(urlEqualTo(REPO_URL)).willReturn(notFound()));

        // when
        RepositoryNotFoundException exception = assertThrows(RepositoryNotFoundException.class,
                () -> githubClient.getRepo(OWNER, REPO));

        // then
        assertEquals("Repository not found on GitHub: octocat/Hello-World", exception.getMessage());
        wireMockServer.verify(1, getRequestedFor(urlEqualTo(REPO_URL)));
    }

    private static ResponseDefinitionBuilder okRepository() {
        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBodyFile("repos/octocat-hello-world.json");
    }

    private void stubResponsesInOrder(ResponseDefinitionBuilder... responses) {
        String currentState = Scenario.STARTED;
        for (int i = 0; i < responses.length; i++) {
            String nextState = "attempt-" + (i + 2);
            boolean isLast = i == responses.length - 1;
            wireMockServer.stubFor(get(urlEqualTo(REPO_URL))
                    .inScenario("github-retry")
                    .whenScenarioStateIs(currentState)
                    .willSetStateTo(isLast ? currentState : nextState)
                    .willReturn(responses[i]));
            currentState = nextState;
        }
    }

}
