package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BotClient {

    private final RestClient restClient;

    public BotClient(RestClient.Builder builder, @Value("${bot.url}") String botUrl) {
        this.restClient = builder.baseUrl(botUrl).build();
    }
    @Retry(name = "botClient")
    @CircuitBreaker(name = "botClient")
    public void sendUpdate(LinkUpdate update) {
        restClient.post().uri("/updates").body(update).retrieve().toBodilessEntity();
    }
}
