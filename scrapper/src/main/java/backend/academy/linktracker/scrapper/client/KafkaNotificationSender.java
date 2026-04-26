package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaNotificationSender implements NotificationSender {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;
    private final ObjectMapper objectMapper;
    private static final Logger log = LoggerFactory.getLogger(KafkaNotificationSender.class);

    public KafkaNotificationSender(
        KafkaTemplate<String, String> kafkaTemplate,
        @Value("${app.kafka.topic.link-updates:link-updates-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void send(LinkUpdate update) {
        try {
            String json = objectMapper.writeValueAsString(update);

            kafkaTemplate.send(topic, String.valueOf(update.id()), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send update to Kafka: {}", update.id(), ex);
                    } else {
                        log.debug("Successfully sent update: {}, offset: {}",
                            update.id(),
                            result.getRecordMetadata().offset());
                    }
                });
        } catch (Exception e) {
            log.error("Failed to serialize update: {}", update.id(), e);
        }
    }
}
