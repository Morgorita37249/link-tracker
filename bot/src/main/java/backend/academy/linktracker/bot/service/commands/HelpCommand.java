package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class HelpCommand implements CommandHandler {

    private final List<CommandHandler> commands;

    public HelpCommand(List<CommandHandler> commands) {
        this.commands = commands;
    }

    public String command() {
        return "/help";
    }

    public String description() {
        return "Показать команды";
    }

    public String handle(String args) {

        StringBuilder help = new StringBuilder("Commands:\n");

        for (CommandHandler cmd : commands) {

            help.append(cmd.command()).append(" - ").append(cmd.description()).append("\n");
        }

        return help.toString();
    }
}
