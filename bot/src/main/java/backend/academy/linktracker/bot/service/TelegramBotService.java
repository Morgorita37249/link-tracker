package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.stereotype.Service;

@Service
public class TelegramBotService {
    private final TelegramBot bot;

    public TelegramBotService(TelegramBot bot) {
        this.bot = bot;
    }
}
//так можно получить телеграмбот в другом классе
// спринг автоматически передаст бин
