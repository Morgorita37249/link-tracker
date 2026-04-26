package backend.academy.linktracker.bot.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.TelegramBotService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KafkaLinkUpdateConsumerTest {

    @Mock
    private TelegramBotService botService;

    @InjectMocks
    private KafkaLinkUpdateConsumer consumer;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldProcessValidMessage() throws Exception {
        LinkUpdate update = new LinkUpdate(1L, "https://test.com", "Test update", List.of(12345L));
        String json = objectMapper.writeValueAsString(update);

        consumer.consume(json);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(botService, times(1)).sendMessage(eq(12345L), messageCaptor.capture());

        assertThat(messageCaptor.getValue()).contains("https://test.com").contains("Test update");
    }

    @Test
    void shouldThrowExceptionForInvalidJson() {
        String invalidJson = "{invalid json}";

        assertThatThrownBy(() -> consumer.consume(invalidJson)).isInstanceOf(JsonProcessingException.class);

        verify(botService, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void shouldThrowExceptionForNullId() throws Exception {
        LinkUpdate update = new LinkUpdate(null, "https://test.com", "Test", List.of(123L));
        String json = objectMapper.writeValueAsString(update);

        assertThatThrownBy(() -> consumer.consume(json))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid id");

        verify(botService, never()).sendMessage(anyLong(), anyString());
    }
}
