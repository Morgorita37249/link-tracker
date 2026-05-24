package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackOverflowAnswersResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackOverflowQuestionResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient {

    private final RestClient restClient;

    public StackOverflowClient(
        RestClient.Builder builder,
        StackoverflowProperties properties
    ) {

        this.restClient = builder
            .baseUrl("https://api.stackexchange.com/2.3")
            .build();
    }
    @Retry(name = "stackoverflowClient")
    @CircuitBreaker(name = "stackoverflowClient")
    public StackOverflowAnswersResponse getAnswers(Long questionId) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}/answers")
                        .queryParam("site", "stackoverflow")
                        .queryParam("filter", "withbody")
                        .build(questionId))
                .retrieve()
                .body(StackOverflowAnswersResponse.class);
    }
    @Retry(name = "stackoverflowClient")
    @CircuitBreaker(name = "stackoverflowClient")
    public StackOverflowQuestionResponse getQuestion(Long questionId) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .build(questionId))
                .retrieve()
                .body(StackOverflowQuestionResponse.class);
    }
}
