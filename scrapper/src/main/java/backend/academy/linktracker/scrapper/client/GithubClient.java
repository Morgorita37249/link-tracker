package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(RestClient.Builder builder, GithubProperties properties) {

        this.restClient = builder.baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "Bearer " + properties.getToken())
                .build();
    }

    @Retry(name = "githubClient")
    @CircuitBreaker(name = "githubClient")
    public List<GithubIssueResponse> getIssues(String owner, String repo) {
        return restClient
                .get()
                .uri("/repos/{owner}/{repo}/issues", owner, repo)
                .retrieve()
                .body(new ParameterizedTypeReference<List<GithubIssueResponse>>() {});
    }
}
