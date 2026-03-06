package backend.academy.linktracker.bot.service.commands;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CommandDispatcher {

    private final Map<String, CommandHandler> commands;

    public CommandDispatcher(List<CommandHandler> handlers) {
        commands = handlers.stream().collect(Collectors.toMap(CommandHandler::command, Function.identity()));
    }

    public String dispatch(Long chatId, String input) {

        if (input == null || input.isBlank()) return "";

        String[] parts = input.split(" ", 2);
        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        if ("/help".equals(command)) {
            return buildHelp();
        }

        CommandHandler handler = commands.get(command);

        if (handler == null) return "Неизвестная команда. Используйте /help, чтобы изучить список команд";

        return handler.handle(chatId, args);
    }

    private String buildHelp() {
        StringBuilder help = new StringBuilder("Commands:\n");

        for (CommandHandler cmd : commands.values()) {
            help.append(cmd.command()).append(" - ").append(cmd.description()).append("\n");
        }

        return help.toString();
    }
}
