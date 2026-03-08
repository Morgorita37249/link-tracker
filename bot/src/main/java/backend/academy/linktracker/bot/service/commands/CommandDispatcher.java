package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.LinkNotFoundException;
import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class CommandDispatcher {

    private final Map<String, CommandHandler> commands;
    private final UserStateService stateService;
    private final ScrapperClient scrapperClient;

    public CommandDispatcher(
            List<CommandHandler> handlers, UserStateService stateService, ScrapperClient scrapperClient) {
        this.commands = handlers.stream().collect(Collectors.toMap(CommandHandler::command, Function.identity()));
        this.stateService = stateService;
        this.scrapperClient = scrapperClient;
    }

    public String dispatch(Long chatId, String input) {
        if (input == null || input.isBlank()) return "";

        if (input.equals("/cancel")) {
            return handleCancel(chatId);
        }
        if (input.equals("/help")) {
            return buildHelp();
        }

        try {
            registerChatIfNeeded(chatId);
        } catch (Exception e) {
            log.error("Failed to register chat: {}", chatId, e);
            return "Ошибка при регистрации чата. Попробуйте позже.";
        }
        UserState currentState = stateService.getState(chatId);

        if (currentState != UserState.IDLE) {

            return handleStateInput(chatId, input, currentState);
        }
        String[] parts = input.split(" ", 2);
        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        CommandHandler handler = commands.get(command);

        if (handler == null) {
            return "Неизвестная команда. Используйте /help, чтобы изучить список команд";
        }

        return handler.handle(chatId, args);
    }

    private void registerChatIfNeeded(Long chatId) {
        try {
            scrapperClient.registerChat(chatId);
            log.info("Chat registered successfully: {}", chatId);
        } catch (Exception e) {
            log.debug("Chat registration status for {}: {}", chatId, e.getMessage());
        }
    }

    private String handleStateInput(Long chatId, String input, UserState state) {
        return switch (state) {
            case WAITING_LINK -> handleWaitingLink(chatId, input);
            case WAITING_TAGS -> handleWaitingTags(chatId, input);
            case WAITING_UNTRACK_LINK -> handleWaitingUntrackLink(chatId, input);
            default -> {
                stateService.clear(chatId);
                yield "Произошла ошибка. Начните заново с /track или /untrack";
            }
        };
    }

    private String handleWaitingLink(Long chatId, String link) {
        if (!isValidUrl(link)) {
            return "Некорректная ссылка. Поддерживаются только GitHub и StackOverflow";
        }

        try {
            var existingLinks = scrapperClient.getLinks(chatId);
            boolean alreadyTracked =
                    existingLinks.links().stream().anyMatch(l -> l.url().equals(link));

            if (alreadyTracked) {
                stateService.clear(chatId);
                return "Ссылка уже отслеживается";
            }
        } catch (Exception e) {
            log.error("Error checking existing links", e);
        }

        stateService.setTempLink(chatId, link);
        stateService.setState(chatId, UserState.WAITING_TAGS);

        return "Введите теги через запятую или отправьте /skip, чтобы пропустить";
    }

    private String handleWaitingUntrackLink(Long chatId, String link) {
        if (!isValidUrl(link)) {
            return "Некорректная ссылка. Поддерживаются только GitHub и StackOverflow";
        }

        try {
            registerChatIfNeeded(chatId);
            scrapperClient.removeLink(chatId, new RemoveLinkRequest(link));
            stateService.clear(chatId);
            return "Ссылка удалена из отслеживания: " + link;
        } catch (LinkNotFoundException e) {
            stateService.clear(chatId);
            return "Ссылка не найдена в вашем списке отслеживания: " + link;
        } catch (Exception e) {
            log.error("Error removing link", e);
            stateService.clear(chatId);
            return "Ошибка при удалении ссылки. Попробуйте позже.";
        }
    }

    private String handleWaitingTags(Long chatId, String tagsInput) {
        String link = stateService.getTempLink(chatId);

        List<String> tags = tagsInput.equals("/skip")
                ? List.of()
                : Arrays.stream(tagsInput.split(","))
                        .map(String::trim)
                        .filter(tag -> !tag.isEmpty())
                        .toList();

        try {
            registerChatIfNeeded(chatId);
            scrapperClient.addLink(chatId, new AddLinkRequest(link, tags, List.of()));
            stateService.clear(chatId);
            return "Ссылка успешно добавлена для отслеживания!";
        } catch (Exception e) {
            log.error("Error adding link", e);
            stateService.clear(chatId);
            return "Ошибка при добавлении ссылки. Попробуйте позже.";
        }
    }

    private String handleCancel(Long chatId) {
        stateService.clear(chatId);
        return "Операция отменена";
    }

    private boolean isValidUrl(String url) {
        return url != null && (url.startsWith("https://github.com/") || url.startsWith("https://stackoverflow.com/"));
    }

    private String buildHelp() {
        StringBuilder help = new StringBuilder("Commands:\n");

        for (CommandHandler cmd : commands.values()) {
            help.append(cmd.command()).append(" - ").append(cmd.description()).append("\n");
        }

        return help.toString();
    }

    private static final Logger log = org.slf4j.LoggerFactory.getLogger(CommandDispatcher.class);
}
