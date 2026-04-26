package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.TelegramBotService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaLinkUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaLinkUpdateConsumer.class);
    private final TelegramBotService botService;
    private final ObjectMapper objectMapper;

    public KafkaLinkUpdateConsumer(TelegramBotService botService) {
        this.botService = botService;
        this.objectMapper = new ObjectMapper();
    }

    @KafkaListener(
            topics = "${app.kafka.topic.link-updates:link-updates-topic}",
            groupId = "bot-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void consume(String messageJson) throws JsonProcessingException {
        log.info("Processing message: {}", messageJson);

        LinkUpdate update = objectMapper.readValue(messageJson, LinkUpdate.class);

        if (update.id() == null || update.id() <= 0) {
            throw new IllegalArgumentException("Invalid id: " + update.id());
        }

        if (update.url() == null || update.url().isBlank()) {
            throw new IllegalArgumentException("URL cannot be empty");
        }

        if (update.tgChatIds() == null || update.tgChatIds().isEmpty()) {
            throw new IllegalArgumentException("No chat IDs provided");
        }

        for (Long chatId : update.tgChatIds()) {
            String message = String.format("Update for link:\n%s\n\n%s", update.url(), update.description());
            botService.sendMessage(chatId, message);
        }

        log.info("Successfully processed update: {}", update.id());
    }
}
