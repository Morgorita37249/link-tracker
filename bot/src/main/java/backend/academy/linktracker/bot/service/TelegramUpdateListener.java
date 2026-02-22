package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.service.commands.CommandDispatcher;
import com.pengrad.telegrambot.UpdatesListener;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class TelegramUpdateListener {

    private final TelegramBotService bot;
    private final CommandDispatcher dispatcher;

    public TelegramUpdateListener(TelegramBotService bot, CommandDispatcher dispatcher) {
        this.bot = bot;
        this.dispatcher = dispatcher;
    }

    @PostConstruct
    public void init() {
        bot.setUpdatesListener(updates -> {
            updates.forEach(update -> {
                var message = update.message();

                if (message != null) {
                    String text = update.message().text();
                    Long chatId = update.message().chat().id();

                    System.out.println("Received: " + text);
                    String response = dispatcher.dispatch(text);
                    bot.sendMessage(chatId, response);
                }
            });

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }
}
