package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements CommandHandler {
    @Override
    public String command() {
        return "/help";
    }

    @Override
    public String description() {
        return "Показать команды";
    }

    @Override
    public String handle(Long chatId, String args) {
        return "";
    }
}
