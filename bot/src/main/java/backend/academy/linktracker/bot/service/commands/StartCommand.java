package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Component;

@Component
public class StartCommand implements CommandHandler {

    @Override
    public String command() {
        return "/start";
    }

    @Override
    public String description() {
        return "Запуск бота";
    }

    @Override
    public String handle(Long chatId, String args) {
        return "Добро пожаловать! Используйте /help, чтобы посмотреть список команд.";
    }
}
