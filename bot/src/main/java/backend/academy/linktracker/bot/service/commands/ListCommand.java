package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.TrackedLinkService;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ListCommand implements CommandHandler {
    private final TrackedLinkService linkService;

    public ListCommand(TrackedLinkService linkService) {
        this.linkService = linkService;
    }

    @Override
    public String command() {
        return "/list";
    }

    @Override
    public String description() {
        return "Показать отслеживаемые ссылки";
    }

    @Override
    public String handle(Long chatId, String args) {
        Set<String> links = linkService.getLinks(chatId);

        if (links.isEmpty()) {
            return "Вы не отслеживаете ни одной ссылки";
        }
        StringBuilder result = new StringBuilder("Отслеживаемые ссылки:\n");

        for (String link : links) {
            result.append("- ").append(link).append("\n");
        }

        return result.toString();
    }
}
