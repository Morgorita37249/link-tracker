package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.linkparser.GitHubLink;
import backend.academy.linktracker.scrapper.linkparser.LinkParserService;
import backend.academy.linktracker.scrapper.linkparser.ParsedLink;
import backend.academy.linktracker.scrapper.linkparser.StackOverflowLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LinkUpdateService {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdateService.class);

    private final LinkRepository linkRepository;
    private final LinkParserService parser;
    private final GithubClient githubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotClient botClient;

    public LinkUpdateService(
        LinkRepository linkRepository,
        LinkParserService parser,
        GithubClient githubClient,
        StackOverflowClient stackOverflowClient,
        BotClient botClient) {
        this.linkRepository = linkRepository;
        this.parser = parser;
        this.githubClient = githubClient;
        this.stackOverflowClient = stackOverflowClient;
        this.botClient = botClient;
    }

    @Value("${app.batch-size:100}")
    private int batchSize = 100;

    private final Map<String, String> lastUpdates = new ConcurrentHashMap<>();

    public void processUpdates() {

        List<LinkResponse> links = linkRepository.getAllLinks();
        log.info("Start checking links. Total: {}", links.size());
        for (int i = 0; i < links.size(); i += batchSize) {
            List<LinkResponse> batch = links.subList(i, Math.min(i + batchSize, links.size()));
            processBatch(batch);
        }
    }

    private void processBatch(List<LinkResponse> batch) {
        for (LinkResponse link : batch) {
            log.info("Checking link: {}", link.url());
            try {
                checkLinkForUpdates(link);
            } catch (Exception e) {
                log.error("Error checking link: {}", link.url(), e);
            }
        }
    }


    private void checkLinkForUpdates(LinkResponse link) {
        ParsedLink parsed = parser.parse(link.url());
        log.info("Parsed link: {} -> {}", link.url(), parsed.getClass().getSimpleName());
        if (parsed instanceof GitHubLink gitHubLink) {
            handleGitHub(link, gitHubLink);
        } else if (parsed instanceof StackOverflowLink soLink) {
            handleStackOverflow(link, soLink);
        }
    }

    private void handleGitHub(LinkResponse link, GitHubLink gitHubLink) {

        var issues = githubClient.getIssues(gitHubLink.owner(), gitHubLink.repo());

        if (issues == null || issues.isEmpty()) return;

        var latest = issues.getFirst();

        String current = latest.created_at();
        String last = lastUpdates.get(link.url());
        log.info("GitHub check: {} / {}", gitHubLink.owner(), gitHubLink.repo());
        log.info("Current: {}, Last: {}", current, last);

        if (last == null || !last.equals(current)) {
            if (latest.pull_request() != null) {
                sendUpdate(
                        link,
                        "Новый PR\n" + "Название: "
                                + latest.title() + "\n" + "Автор: "
                                + latest.user().login() + "\n" + "Время: "
                                + formatTime(latest.created_at()) + "\n" + "Описание: "
                                + preview(latest.body()));
            } else {
                sendUpdate(
                        link,
                        "Новый Issue\n" + "Название: "
                                + latest.title() + "\n" + "Автор: "
                                + latest.user().login() + "\n" + "Время: "
                                + formatTime(latest.created_at()) + "\n" + "Описание: "
                                + preview(latest.body()));
            }
            log.info("CHANGE DETECTED for GitHub link: {}", link.url());
        }

        lastUpdates.put(link.url(), current);
    }

    private String formatTime(String isoTime) {
        if (isoTime == null) return "";

        OffsetDateTime dateTime = OffsetDateTime.parse(isoTime);

        return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    private void handleStackOverflow(LinkResponse link, StackOverflowLink soLink) {

        var response = stackOverflowClient.getAnswers(soLink.questionId());

        if (response == null || response.items().isEmpty()) return;

        var latest = response.items().getFirst();

        String current = String.valueOf(latest.creation_date());
        String last = lastUpdates.get(link.url());
        log.info("StackOverflow check: {}", soLink.questionId());
        log.info("Current: {}, Last: {}", current, last);

        if (last == null || !last.equals(current)) {
            sendUpdate(
                    link,
                    "Новый ответ\n" + "Автор: "
                            + latest.owner().display_name() + "\n" + "Время: "
                            + formatUnixTime(latest.creation_date()) + "\n" + "Ответ: "
                            + preview(latest.body()));
            log.info("CHANGE DETECTED for StackOverflow link: {}", link.url());
        }

        lastUpdates.put(link.url(), current);
    }

    private String formatUnixTime(long timestamp) {
        return Instant.ofEpochSecond(timestamp)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    private String preview(String text) {
        if (text == null) return "";
        return text.length() > 200 ? text.substring(0, 200) : text;
    }

    private void sendUpdate(LinkResponse link, String description) {

        List<Long> chatIds = linkRepository.findChatsByUrl(link.url());

        if (chatIds.isEmpty()) {
            return;
        }

        LinkUpdate update = new LinkUpdate(link.id(), link.url(), description, chatIds);

        try {
            botClient.sendUpdate(update);
            log.info("Sent update for link: {} to chats: {}", link.url(), chatIds);
        } catch (Exception e) {
            log.error("Failed to send update to bot", e);
        }
    }
}
