package backend.academy.linktracker.scrapper.client;


import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HttpNotificationSenderTest {

    @Mock
    private BotClient botClient;

    @InjectMocks
    private HttpNotificationSender httpNotificationSender;

    @Test
    void shouldSendViaHttp() {
        LinkUpdate update = new LinkUpdate(1L, "https://test.com", "Description", List.of(123L));

        httpNotificationSender.send(update);

        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(botClient, times(1)).sendUpdate(captor.capture());

        assertThat(captor.getValue().id()).isEqualTo(1L);
        assertThat(captor.getValue().url()).isEqualTo("https://test.com");
    }

    @Test
    void shouldThrowExceptionWhenHttpFails() {
        LinkUpdate update = new LinkUpdate(1L, "https://test.com", "Description", List.of(123L));
        doThrow(new RuntimeException("HTTP error")).when(botClient).sendUpdate(any());

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            httpNotificationSender.send(update);
        });
    }
}
