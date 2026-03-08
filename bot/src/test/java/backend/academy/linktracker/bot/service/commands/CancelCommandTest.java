package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CancelCommandTest {

    private UserStateService stateService;
    private CancelCommand command;

    @BeforeEach
    void setUp() {
        stateService = new UserStateService();
        command = new CancelCommand(stateService);
    }

    @Test
    void shouldReturnMessageWhenNoActiveOperation() {

        String result = command.handle(1L, "");

        assertEquals("Нет активной операции для отмены", result);
    }

    @Test
    void shouldCancelTrackProcess() {

        stateService.setState(1L, UserState.WAITING_LINK);

        String result = command.handle(1L, "");

        assertEquals("Добавление ссылки отменено", result);
        assertEquals(UserState.IDLE, stateService.getState(1L));
    }

    @Test
    void shouldCancelUntrackProcess() {

        stateService.setState(1L, UserState.WAITING_UNTRACK_LINK);

        String result = command.handle(1L, "");

        assertEquals("Удаление ссылки отменено", result);
        assertEquals(UserState.IDLE, stateService.getState(1L));
    }
}
