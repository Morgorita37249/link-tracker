package backend.academy.linktracker.bot.service;


import backend.academy.linktracker.bot.service.commands.CommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Profile("!test")
public class TelegramBotMenuInitializer {

    private final TelegramBot bot;
    private final List<CommandHandler> handlers;

    public TelegramBotMenuInitializer(
        TelegramBot bot,
        List<CommandHandler> handlers
    ) {
        this.bot = bot;
        this.handlers = handlers;
    }

    @PostConstruct
    public void init() {

        BotCommand[] commands = handlers.stream()
            .map(handler ->
                new BotCommand(
                    handler.command(),
                    handler.description()
                )
            )
            .toArray(BotCommand[]::new);

        bot.execute(new SetMyCommands(commands));
    }
}
