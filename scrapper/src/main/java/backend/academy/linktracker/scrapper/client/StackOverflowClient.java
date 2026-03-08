package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient {

    private final RestClient restClient;
    private final StackoverflowProperties properties;

    public StackOverflowClient(RestClient.Builder builder, StackoverflowProperties properties) {

        this.restClient = builder.baseUrl("https://api.stackexchange.com/2.3").build();

        this.properties = properties;
    }

    public StackOverflowResponse getQuestion(Long id) {

        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .queryParam("key", properties.getKey())
                        .queryParam("access_token", properties.getAccessToken())
                        .build(id))
                .retrieve()
                .body(StackOverflowResponse.class);
    }
}
