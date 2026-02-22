package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Component;

@Component
public class StartCommand implements CommandHandler {
    public String command() {
        return "/start";
    }

    public String description() {
        return "Запуск бота";
    }

    public String handle(String args) {
        return "Добро пожаловать! Используйте /help, чтобы посмотреть список команд.";
    }
}
