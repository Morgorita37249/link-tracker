package backend.academy.linktracker.bot.controller;

import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.TelegramBotService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class UpdateControllerTest {

    private final TelegramBotService bot = Mockito.mock(TelegramBotService.class);

    private final UpdateController controller = new UpdateController(bot);

    @Test
    void shouldSendMessagesToAllChats() {

        LinkUpdate update = new LinkUpdate(1L, "https://github.com/test/repo", "Repository updated", List.of(1L, 2L));

        controller.update(update);

        verify(bot).sendMessage(Mockito.eq(1L), Mockito.anyString());
        verify(bot).sendMessage(Mockito.eq(2L), Mockito.anyString());
    }
}
