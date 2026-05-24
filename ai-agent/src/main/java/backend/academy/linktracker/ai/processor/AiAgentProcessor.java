package backend.academy.linktracker.ai.processor;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.service.FilterService;
import backend.academy.linktracker.ai.service.SummarizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AiAgentProcessor {
    private static final Logger log = LoggerFactory.getLogger(AiAgentProcessor.class);
    private final FilterService filterService;
    private final SummarizationService summarizationService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String outputTopic;

    public AiAgentProcessor(
            FilterService filterService,
            SummarizationService summarizationService,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${ai-agent.kafka.output-topic:link.processed-updates}") String outputTopic) {
        this.filterService = filterService;
        this.summarizationService = summarizationService;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
        this.outputTopic = outputTopic;
    }

    @KafkaListener(topics = "${ai-agent.kafka.input-topic:link.raw-updates}", groupId = "ai-agent-group")
    public void process(String messageJson) {
        try {
            log.info("Received message from Kafka: {}", messageJson);
            RawLinkUpdate update = objectMapper.readValue(messageJson, RawLinkUpdate.class);

            if (!filterService.shouldProcess(update)) {
                log.info("Update {} filtered out, not publishing", update.id());
                return;
            }
            String summarized = summarizationService.summarizeIfNeeded(update.description());

            ProcessedLinkUpdate output =
                    new ProcessedLinkUpdate(update.id(), summarized, update.tgChatIds(), "DEFAULT");

            String outputJson = objectMapper.writeValueAsString(output);
            kafkaTemplate.send(outputTopic, outputJson);
            log.info("Update {} published to topic {}", update.id(), outputTopic);

        } catch (Exception e) {
            log.error("Failed to process message: {}", e.getMessage(), e);
        }
    }
}
