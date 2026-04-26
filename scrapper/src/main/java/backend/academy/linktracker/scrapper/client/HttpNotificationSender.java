package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.transport", havingValue = "http")
public class HttpNotificationSender implements NotificationSender {

    private final BotClient botClient;

    public HttpNotificationSender(BotClient botClient) {
        this.botClient = botClient;
    }

    @Override
    public void send(LinkUpdate update) {
        try {
            botClient.sendUpdate(update);
            log.debug("Successfully sent update via HTTP: {}", update.id());
        } catch (Exception e) {
            log.error("Failed to send update via HTTP: {}", update.id(), e);
            throw new RuntimeException("Failed to send update to bot", e);
        }
    }

    private static final Logger log = LoggerFactory.getLogger(HttpNotificationSender.class);
}
