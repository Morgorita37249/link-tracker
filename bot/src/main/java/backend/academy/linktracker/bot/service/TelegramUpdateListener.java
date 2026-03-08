package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.service.commands.CommandDispatcher;
import com.pengrad.telegrambot.UpdatesListener;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TelegramUpdateListener {

    private static final Logger log = LoggerFactory.getLogger(TelegramUpdateListener.class);

    private final TelegramBotService bot;
    private final CommandDispatcher dispatcher;

    public TelegramUpdateListener(
            TelegramBotService bot,
            CommandDispatcher dispatcher,
            UserStateService stateService,
            ScrapperClient scrapperClient) {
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

                    log.info("Received update: chatId={} text={}", chatId, text);

                    String response = dispatcher.dispatch(chatId, text);
                    bot.sendMessage(chatId, response);

                    log.info("Sending response: chatId={} response={}", chatId, response);
                }
            });

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }
}
