package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.properties.SummarizationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SummarizationService {
    private static final Logger log = LoggerFactory.getLogger(SummarizationService.class);
    private final SummarizationProperties summarizationProperties;

    public SummarizationService(SummarizationProperties summarizationProperties) {
        this.summarizationProperties = summarizationProperties;
    }

    public String summarizeIfNeeded(String text) {
        if (text == null) return "";

        if (text.length() <= summarizationProperties.getThreshold()) {
            log.debug("Text short enough, no summarization");
            return text;
        }

        log.info("Text too long ({} chars), summarizing", text.length());

        if ("ai".equalsIgnoreCase(summarizationProperties.getMode())) {
            return callAiApi(text);
        }

        return text.substring(0, summarizationProperties.getThreshold()) + "...";
    }

    private String callAiApi(String text) {
        // TODO: Реализовать вызов Hugging Face или YandexGPT
        log.warn("AI API not implemented, using truncation");
        return text.substring(0, summarizationProperties.getThreshold()) + "...";
    }
}
