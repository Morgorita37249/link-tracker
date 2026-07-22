package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.service.commands.CommandHandler;
import com.pengrad.telegrambot.model.BotCommand;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class TelegramBotMenuInitializer {

    private final TelegramBotService bot;
    private final List<CommandHandler> handlers;

    public TelegramBotMenuInitializer(TelegramBotService bot, List<CommandHandler> handlers) {
        this.bot = bot;
        this.handlers = handlers;
    }

    @PostConstruct
    public void init() {

        BotCommand[] commands = handlers.stream()
                .map(handler -> new BotCommand(handler.command(), handler.description()))
                .toArray(BotCommand[]::new);
        bot.setMyCommands(commands);
    }
}
