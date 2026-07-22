package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TrackCommandTest {

    private UserStateService stateService;
    private TrackCommand command;

    @BeforeEach
    void setUp() {
        stateService = new UserStateService();
        command = new TrackCommand(stateService);
    }

    @Test
    void shouldStartTrackDialog() {

        String result = command.handle(1L, "");

        assertEquals(UserState.WAITING_LINK, stateService.getState(1L));
        assertEquals("Отправьте ссылку для отслеживания", result);
    }
}
