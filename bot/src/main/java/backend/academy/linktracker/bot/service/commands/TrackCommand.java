package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.TrackedLinkService;
import backend.academy.linktracker.bot.service.linkparser.LinkParserService;
import backend.academy.linktracker.bot.service.linkparser.ParsedLink;
import org.springframework.stereotype.Component;

@Component
public class TrackCommand implements CommandHandler {

    private final TrackedLinkService linkService;
    private final LinkParserService parser;

    public TrackCommand(TrackedLinkService linkService, LinkParserService parser) {
        this.linkService = linkService;
        this.parser = parser;
    }

    @Override
    public String command() {
        return "/track";
    }

    @Override
    public String description() {
        return "Начать отслеживание ссылки /track <url>";
    }

    @Override
    public String handle(Long chatId, String args) {
        if (args == null || args.isBlank()) {
            return "Использование: /track <url>";
        }

        ParsedLink parsed = parser.parse(args);
        if (parsed == null) {
            return "Ссылка некорректная или не поддерживается";
        }

        linkService.addLink(chatId, args);

        return "Ссылка добавлена: " + args;
    }
}
