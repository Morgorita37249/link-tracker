package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BotCommandsTest {

    private CommandDispatcher dispatcher;

    @BeforeEach
    void setup() {
        dispatcher = new CommandDispatcher(List.of(new StartCommand(), new HelpCommand()));
    }

    @Test
    void testStartCommand() {
        String response = dispatcher.dispatch(1L, "/start");
        assertEquals("Добро пожаловать! Используйте /help, чтобы посмотреть список команд.", response);
    }

    @Test
    void testHelpCommand() {
        String response = dispatcher.dispatch(1L, "/help");
        assertTrue(response.contains("/start -"));
        assertTrue(response.contains("/help -"));
    }

    @Test
    void testUnknownCommand() {
        String response = dispatcher.dispatch(1L, "/abracadabra");
        assertEquals("Неизвестная команда. Используйте /help, чтобы изучить список команд", response);
    }
}
