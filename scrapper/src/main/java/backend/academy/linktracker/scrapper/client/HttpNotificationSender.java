package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.transport", havingValue = "http")
public class HttpNotificationSender implements NotificationSender {

    private final BotClient botClient;
    private final KafkaNotificationSender kafkaFallback;

    public HttpNotificationSender(BotClient botClient, KafkaNotificationSender kafkaFallback) {
        this.botClient = botClient;
        this.kafkaFallback = kafkaFallback;
    }

    @Override
    @Retry(name = "botClient")
    @CircuitBreaker(name = "botClient", fallbackMethod = "sendViaKafka")
    public void send(LinkUpdate update) {
        try {
            botClient.sendUpdate(update);
            log.debug("Successfully sent update via HTTP: {}", update.id());
        } catch (Exception e) {
            log.error("Failed to send update via HTTP: {}", update.id(), e);
            throw new RuntimeException("Failed to send update to bot", e);
        }
    }

    @SuppressWarnings("unused")
    private void sendViaKafka(LinkUpdate update, Exception e) {
        log.warn("HTTP transport failed, falling back to Kafka. Error: {}", e.getMessage());
        kafkaFallback.send(update);
    }

    private static final Logger log = LoggerFactory.getLogger(HttpNotificationSender.class);
}
