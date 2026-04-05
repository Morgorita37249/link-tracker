package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackOverflowAnswersResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackOverflowQuestionResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient {

    private final RestClient restClient;

    public StackOverflowClient(RestClient.Builder builder) {

        this.restClient = builder.baseUrl("https://api.stackexchange.com/2.3").build();
    }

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
