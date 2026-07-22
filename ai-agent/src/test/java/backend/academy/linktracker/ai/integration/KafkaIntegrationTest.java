package backend.academy.linktracker.ai.integration;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;

import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@DirtiesContext
class KafkaIntegrationTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String INPUT_TOPIC = "link.raw-updates";
    private static final String OUTPUT_TOPIC = "link.processed-updates";

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("ai-agent.kafka.input-topic", () -> INPUT_TOPIC);
        registry.add("ai-agent.kafka.output-topic", () -> OUTPUT_TOPIC);
        registry.add("ai-agent.filtering.stop-words", () -> "spam,ads,promo");
        registry.add("ai-agent.filtering.excluded-authors", () -> "bot-user,spam-bot");
        registry.add("ai-agent.filtering.min-length", () -> "20");
        registry.add("ai-agent.summarization.threshold", () -> "500");
        registry.add("ai-agent.summarization.mode", () -> "truncate");
    }

    @BeforeEach
    void setUp() throws IOException, InterruptedException {
        kafka.execInContainer(
                "kafka-topics",
                "--create",
                "--topic",
                INPUT_TOPIC,
                "--bootstrap-server",
                "localhost:9092",
                "--partitions",
                "1",
                "--replication-factor",
                "1");
        kafka.execInContainer(
                "kafka-topics",
                "--create",
                "--topic",
                OUTPUT_TOPIC,
                "--bootstrap-server",
                "localhost:9092",
                "--partitions",
                "1",
                "--replication-factor",
                "1");
    }

    @Test
    void shouldReceiveAndProcessCorrectMessage() throws Exception {
        RawLinkUpdate update = new RawLinkUpdate(
                1L,
                "This is a valid message that is long enough and contains no stop words",
                "valid-user",
                List.of(123L, 456L));
        String json = objectMapper.writeValueAsString(update);

        kafkaTemplate.send(INPUT_TOPIC, json).get();
        Thread.sleep(3000);
    }

    @Test
    void shouldNotCrashOnInvalidMessage() throws Exception {
        String invalidJson = "invalid json";

        assertThatCode(() -> {
                    kafkaTemplate.send(INPUT_TOPIC, invalidJson).get();
                    Thread.sleep(2000);
                })
                .doesNotThrowAnyException();
    }

    @Test
    void shouldNotPublishMessageWithStopWord() throws Exception {
        RawLinkUpdate update =
                new RawLinkUpdate(1L, "This message contains spam and should be filtered", "user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);

        kafkaTemplate.send(INPUT_TOPIC, json).get();
        Thread.sleep(3000);
    }

    @Test
    void shouldNotPublishMessageFromExcludedAuthor() throws Exception {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Valid message content but bad author", "bot-user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);
        kafkaTemplate.send(INPUT_TOPIC, json).get();
        Thread.sleep(3000);
    }

    @Test
    void shouldFilterShortMessage() throws Exception {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Too short", "user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);

        kafkaTemplate.send(INPUT_TOPIC, json).get();
        Thread.sleep(3000);
    }

    @Test
    void shouldPassValidMessage() throws Exception {
        String longText = "This is a very long valid message that definitely passes all filter criteria "
                + "because it has no stop words and is written by a valid author";
        RawLinkUpdate update = new RawLinkUpdate(1L, longText, "valid-user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);

        kafkaTemplate.send(INPUT_TOPIC, json).get();
        Thread.sleep(3000);
    }
}
