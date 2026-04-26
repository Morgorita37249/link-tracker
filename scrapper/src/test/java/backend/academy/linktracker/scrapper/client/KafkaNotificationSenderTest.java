package backend.academy.linktracker.scrapper.client;

import static org.assertj.core.api.Assertions.assertThatCode;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class KafkaNotificationSenderTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Test
    void shouldSendMessageToKafka() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            LinkUpdate update = new LinkUpdate(1L, "https://test.com", "Test", List.of(123L));
            String json = new ObjectMapper().writeValueAsString(update);

            ProducerRecord<String, String> record =
                    new ProducerRecord<>("link-updates-topic", String.valueOf(update.id()), json);

            assertThatCode(() -> producer.send(record).get()).doesNotThrowAnyException();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
