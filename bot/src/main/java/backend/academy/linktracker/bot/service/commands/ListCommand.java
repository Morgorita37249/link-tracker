package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ListCommand implements CommandHandler {

    private final ScrapperClient client;

    public ListCommand(ScrapperClient client) {
        this.client = client;
    }

    @Override
    public String command() {
        return "/list";
    }

    @Override
    public String description() {
        return "Показать отслеживаемые ссылки, дополнительно можно передать тег";
    }

    @Override
    public String handle(Long chatId, String args) {
        ListLinksResponse response = client.getLinks(chatId);

        if (response.links() == null || response.links().isEmpty()) {
            return "У вас нет отслеживаемых ссылок";
        }

        List<LinkResponse> links = response.links();

        String tagFilter = args != null && !args.isBlank() ? args.trim() : null;

        if (tagFilter != null) {
            links = links.stream()
                    .filter(link -> link.tags() != null && link.tags().contains(tagFilter))
                    .toList();

            if (links.isEmpty()) {
                return "Нет ссылок с тегом \"" + tagFilter + "\"";
            }
        }

        StringBuilder result = new StringBuilder();

        if (tagFilter != null) {
            result.append("Ссылки с тегом \"").append(tagFilter).append("\":\n\n");
        } else {
            result.append("Ваши отслеживаемые ссылки:\n\n");
        }

        for (int i = 0; i < links.size(); i++) {
            LinkResponse link = links.get(i);

            result.append(i + 1).append(". ").append(link.url()).append("\n");

            if (link.tags() != null && !link.tags().isEmpty()) {
                result.append("   Теги: ")
                        .append(String.join(", ", link.tags()))
                        .append("\n");
            }

            if (i < links.size() - 1) {
                result.append("\n");
            }
        }

        return result.toString();
    }
}
