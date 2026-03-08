package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.GithubRepoResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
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

    public GithubRepoResponse getRepository(String owner, String repo) {

        return restClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .body(GithubRepoResponse.class);
    }
}
