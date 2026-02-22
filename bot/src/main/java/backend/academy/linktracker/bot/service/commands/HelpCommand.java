package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class HelpCommand implements CommandHandler {

    public String command() {
        return "/help";
    }

    public String description() {
        return "Показать команды";
    }

    public String handle(String args) {
        return "";
    }
}
