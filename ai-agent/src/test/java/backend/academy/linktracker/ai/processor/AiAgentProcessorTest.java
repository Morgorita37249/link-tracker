package backend.academy.linktracker.ai.processor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.service.FilterService;
import backend.academy.linktracker.ai.service.SummarizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class AiAgentProcessorTest {

    @Mock
    private FilterService filterService;

    @Mock
    private SummarizationService summarizationService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    private AiAgentProcessor processor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        processor = new AiAgentProcessor(filterService, summarizationService, kafkaTemplate, "link.processed-updates");
    }

    @Test
    void shouldNotPublishFilteredUpdate() throws Exception {
        RawLinkUpdate update = new RawLinkUpdate(1L, "filtered text", "user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);
        when(filterService.shouldProcess(update)).thenReturn(false);

        processor.process(json);

        verify(kafkaTemplate, never()).send(anyString(), anyString());
    }

    @Test
    void shouldPublishValidUpdate() throws Exception {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Valid text", "user", List.of(123L));
        String json = objectMapper.writeValueAsString(update);
        String summarized = "Summarized text";

        when(filterService.shouldProcess(update)).thenReturn(true);
        when(summarizationService.summarizeIfNeeded("Valid text")).thenReturn(summarized);

        processor.process(json);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate, times(1)).send(eq("link.processed-updates"), captor.capture());

        ProcessedLinkUpdate result = objectMapper.readValue(captor.getValue(), ProcessedLinkUpdate.class);
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.description()).isEqualTo(summarized);
        assertThat(result.tgChatIds()).containsExactly(123L);
        assertThat(result.priority()).isEqualTo("DEFAULT");
    }

    @Test
    void shouldNotCrashOnInvalidMessage() {
        String invalidJson = "{ invalid json }";

        assertThatCode(() -> processor.process(invalidJson)).doesNotThrowAnyException();

        verify(kafkaTemplate, never()).send(anyString(), anyString());
    }

    @Test
    void shouldNotCrashOnNullMessage() {
        assertThatCode(() -> processor.process(null)).doesNotThrowAnyException();
    }

    @Test
    void shouldNotCrashOnEmptyMessage() {
        assertThatCode(() -> processor.process("")).doesNotThrowAnyException();
    }
}
