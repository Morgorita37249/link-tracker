package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UntrackCommandTest {

    private UserStateService stateService;
    private UntrackCommand command;

    @BeforeEach
    void setUp() {
        stateService = new UserStateService();
        command = new UntrackCommand(stateService);
    }

    @Test
    void shouldStartUntrackDialog() {

        String result = command.handle(1L, "");

        assertEquals(UserState.WAITING_UNTRACK_LINK, stateService.getState(1L));
        assertEquals("Отправьте ссылку, которую хотите перестать отслеживать", result);
    }

    @Test
    void shouldResetPreviousState() {

        stateService.setState(1L, UserState.WAITING_LINK);

        command.handle(1L, "");

        assertEquals(UserState.WAITING_UNTRACK_LINK, stateService.getState(1L));
    }
}
