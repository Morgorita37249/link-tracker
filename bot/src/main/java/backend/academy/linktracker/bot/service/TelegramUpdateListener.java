package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.service.commands.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class TelegramUpdateListener {

    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

    public TelegramUpdateListener(TelegramBot bot, CommandDispatcher dispatcher) {
        this.bot = bot;
        this.dispatcher = dispatcher;
    }

    @PostConstruct
    public void init() {
        bot.setUpdatesListener(updates -> {
            updates.forEach(update -> {
                var message = update.message();// todo: проверить тип

                if (message != null) {
                    String text = update.message().text();
                    Long chatId = update.message().chat().id();

                    System.out.println("Received: " + text);
                    String response = dispatcher.dispatch(text);
                    bot.execute(new SendMessage(chatId, response));
                }
            });

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

}
