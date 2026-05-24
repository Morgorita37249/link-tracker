package backend.academy.linktracker.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.ai.properties.SummarizationProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SummarizationServiceTest {

    private SummarizationService summarizationService;
    private SummarizationProperties summarizationProperties;

    @BeforeEach
    void setUp() {
        summarizationProperties = new SummarizationProperties();
        summarizationProperties.setThreshold(500);
        summarizationProperties.setMode("truncate");
        summarizationService = new SummarizationService(summarizationProperties);
    }

    @Test
    void shouldNotSummarizeShortText() {
        String text = "Short text under threshold.";

        String result = summarizationService.summarizeIfNeeded(text);

        assertThat(result).isEqualTo(text);
        assertThat(result).doesNotEndWith("...");
    }

    @Test
    void shouldNotSummarizeExactThresholdText() {
        String text = "x".repeat(500);

        String result = summarizationService.summarizeIfNeeded(text);

        assertThat(result).isEqualTo(text);
        assertThat(result).doesNotEndWith("...");
    }

    @Test
    void shouldSummarizeLongText() {
        String text = "x".repeat(1000);

        String result = summarizationService.summarizeIfNeeded(text);

        assertThat(result).hasSize(503);
        assertThat(result).endsWith("...");
        assertThat(result).isNotEqualTo(text);
    }

    @Test
    void summarizeKeepsBeginning() {
        String beginning = "This is the beginning of a very long text. ";
        String text = beginning + "x".repeat(1000);

        String result = summarizationService.summarizeIfNeeded(text);

        int expectedLength = Math.min(500, text.length());
        assertThat(result).startsWith(text.substring(0, expectedLength));
        assertThat(result).endsWith("...");
    }

    @Test
    void shouldHandleNullText() {
        String result = summarizationService.summarizeIfNeeded(null);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleEmptyText() {
        String result = summarizationService.summarizeIfNeeded("");

        assertThat(result).isEmpty();
    }
}
