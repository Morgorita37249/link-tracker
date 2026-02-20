package backend.academy.linktracker.bot.service.commands;

import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CommandDispatcher {

    private final Map<String, CommandHandler> commands;

    public CommandDispatcher(List<CommandHandler> handlers) {
        commands = handlers.stream().collect(Collectors.toMap(CommandHandler::command, Function.identity()));
    }

    public String dispatch(String input) {

        if (input == null || input.isBlank()) return "";

        String[] parts = input.split(" ", 2);

        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        CommandHandler handler = commands.get(command);

        if (handler == null) return "Unknown command";

        return handler.handle(args);
    }

    public Collection<CommandHandler> getCommands() {
        return commands.values();
    }
}
