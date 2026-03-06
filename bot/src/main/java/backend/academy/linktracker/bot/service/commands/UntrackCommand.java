package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.TrackedLinkService;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand implements CommandHandler {
    private final TrackedLinkService linkService;

    public UntrackCommand(TrackedLinkService linkService) {
        this.linkService = linkService;
    }

    @Override
    public String command() {
        return "/untrack";
    }

    @Override
    public String description() {
        return "Прекратить отслеживание ссылки /untrack <url>";
    }

    @Override
    public String handle(Long chatId, String args) {
        if (args == null || args.isBlank()) {
            return "Использование: /untrack <url>";
        }
        linkService.removeLink(chatId, args);

        return "Ссылка удалена: " + args;
    }
}
