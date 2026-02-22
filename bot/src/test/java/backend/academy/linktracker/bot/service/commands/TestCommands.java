package backend.academy.linktracker.bot.service.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestCommands {

    private CommandDispatcher dispatcher;

    @BeforeEach
    void setup(){
        dispatcher = new CommandDispatcher(
            List.of(
                new StartCommand(),
                new HelpCommand()
            )
        );
    }

    @Test
    void testStartCommand(){
        String response = dispatcher.dispatch("/start");
        assertEquals( "Добро пожаловать! Используйте /help, чтобы посмотреть список команд.", response);
    }

    @Test
    void testHelpCommand(){
        String response = dispatcher.dispatch("/help");
        assertTrue(response.contains("/start -"));
        assertTrue(response.contains("/help -"));
    }

    @Test
    void testUnknownCommand(){
        String response = dispatcher.dispatch("/abracadabra");
        assertEquals( "Неизвестная команда. Используйте /help, чтобы изучить список команд" ,response);

    }
}
