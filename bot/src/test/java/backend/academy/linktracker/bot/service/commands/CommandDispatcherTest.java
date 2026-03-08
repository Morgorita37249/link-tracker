package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class CommandDispatcherTest {

    private final UserStateService stateService = new UserStateService();
    private final ScrapperClient scrapperClient = Mockito.mock(ScrapperClient.class);

    private final CommandDispatcher dispatcher = new CommandDispatcher(
            List.of(
                    new TrackCommand(stateService),
                    new UntrackCommand(stateService),
                    new HelpCommand(),
                    new StartCommand()),
            stateService,
            scrapperClient);

    @Test
    void shouldHandleUnknownCommand() {

        String result = dispatcher.dispatch(1L, "/unknown");

        assertTrue(result.contains("Неизвестная команда"));
    }

    @Test
    void shouldStartTrackDialog() {

        String result = dispatcher.dispatch(1L, "/track");

        assertEquals(UserState.WAITING_LINK, stateService.getState(1L));
        assertTrue(result.contains("Отправьте ссылку"));
    }

    @Test
    void shouldRejectInvalidLink() {

        dispatcher.dispatch(1L, "/track");

        String result = dispatcher.dispatch(1L, "invalid");

        assertTrue(result.contains("Некорректная ссылка"));
    }

    @Test
    void shouldAcceptValidLink() {

        when(scrapperClient.getLinks(1L)).thenReturn(new ListLinksResponse(List.of(), 0));

        dispatcher.dispatch(1L, "/track");

        String result = dispatcher.dispatch(1L, "https://github.com/user/repo");

        assertEquals(UserState.WAITING_TAGS, stateService.getState(1L));
        assertTrue(result.contains("Введите теги"));
    }
}
