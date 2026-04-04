package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BotClient {

    private final RestClient restClient;

    public BotClient(RestClient.Builder builder,
                     @Value("${bot.url}") String botUrl) {
        this.restClient = builder.baseUrl(botUrl).build();
    }

    public void sendUpdate(LinkUpdate update) {
        restClient.post()
            .uri("/updates")
            .body(update)
            .retrieve()
            .toBodilessEntity();
    }
}
