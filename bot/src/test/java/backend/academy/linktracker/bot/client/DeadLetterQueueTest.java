package backend.academy.linktracker.bot.client;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.DeleteTopicsResult;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(
        properties = {
            "app.transport=kafka",
            "app.kafka.dlt.max-attempts=2",
            "spring.kafka.consumer.auto-offset-reset=earliest"
        })
class DeadLetterQueueTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;MODE=PostgreSQL");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.H2Dialect");
    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private KafkaConsumer<String, String> dltConsumer;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        Properties adminProps = new Properties();
        adminProps.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        try (AdminClient admin = AdminClient.create(adminProps)) {
            DeleteTopicsResult result = admin.deleteTopics(Set.of("link-updates-topic.dlt"));
            try {
                result.all().get();
            } catch (Exception e) {
            }
        } catch (Exception e) {
        }

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "dlt-test-group-" + System.currentTimeMillis());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        dltConsumer = new KafkaConsumer<>(props);
        dltConsumer.subscribe(List.of("link-updates-topic.dlt"));
    }

    @AfterEach
    void tearDown() {
        if (dltConsumer != null) {
            dltConsumer.close();
        }
    }

    @Test
    void shouldSendInvalidMessageToDLQ() throws Exception {
        String invalidJson = "{\"url\":\"https://test.com\",\"description\":\"test\",\"tgChatIds\":[123]}";

        kafkaTemplate.send("link-updates-topic", "1", invalidJson);

        Thread.sleep(5000);

        ConsumerRecords<String, String> records = dltConsumer.poll(Duration.ofSeconds(10));

        assertThat(records).isNotEmpty();
        String dltMessage = records.iterator().next().value();
        assertThat(dltMessage).contains("https://test.com");
    }

    @Test
    void shouldSendValidMessageToNormalTopic() throws Exception {
        LinkUpdate validUpdate = new LinkUpdate(1L, "https://test.com", "Test", List.of(123L));
        String validJson = objectMapper.writeValueAsString(validUpdate);

        kafkaTemplate.send("link-updates-topic", "1", validJson);

        Thread.sleep(3000);
        ConsumerRecords<String, String> records = dltConsumer.poll(Duration.ofSeconds(3));

        assertThat(records).isEmpty();
    }
}
