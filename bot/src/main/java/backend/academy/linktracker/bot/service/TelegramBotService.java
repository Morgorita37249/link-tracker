package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import org.springframework.stereotype.Service;

@Service
public class TelegramBotService {
    private final TelegramBot bot;

    public TelegramBotService(TelegramBot bot) {
        this.bot = bot;
    }

    public void sendMessage(Long chatId, String text) {
        bot.execute(new SendMessage(chatId, text));
    }

    public void setMyCommands(BotCommand[] commands) {
        bot.execute(new SetMyCommands(commands));
    }

    public void setUpdatesListener(UpdatesListener listener) {
        bot.setUpdatesListener(listener);
    }
}
