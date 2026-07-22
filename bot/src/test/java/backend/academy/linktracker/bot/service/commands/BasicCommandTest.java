package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BasicCommandTest {

    @Test
    void startCommandShouldReturnWelcomeMessage() {

        StartCommand command = new StartCommand();

        String result = command.handle(1L, "");

        assertTrue(result.contains("Добро пожаловать"));
    }

    @Test
    void helpCommandShouldReturnEmptyString() {

        HelpCommand command = new HelpCommand();

        String result = command.handle(1L, "");

        assertEquals("", result);
    }

    @Test
    void commandNamesShouldMatch() {

        StartCommand start = new StartCommand();
        HelpCommand help = new HelpCommand();

        assertEquals("/start", start.command());
        assertEquals("/help", help.command());
    }
}
