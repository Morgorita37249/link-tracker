package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.NotificationSender;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.linkparser.GitHubLink;
import backend.academy.linktracker.scrapper.linkparser.LinkParserService;
import backend.academy.linktracker.scrapper.linkparser.ParsedLink;
import backend.academy.linktracker.scrapper.linkparser.StackOverflowLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LinkUpdateService {
    private static final Logger log = LoggerFactory.getLogger(LinkUpdateService.class);

    private final LinkRepository linkRepository;
    private final LinkParserService parser;
    private final GithubClient githubClient;
    private final StackOverflowClient stackOverflowClient;
    private final NotificationSender sender;

    public LinkUpdateService(
            LinkRepository linkRepository,
            LinkParserService parser,
            GithubClient githubClient,
            StackOverflowClient stackOverflowClient,
            NotificationSender sender) {
        this.linkRepository = linkRepository;
        this.parser = parser;
        this.githubClient = githubClient;
        this.stackOverflowClient = stackOverflowClient;
        this.sender = sender;
    }

    @Value("${app.batch-size:100}")
    private int batchSize = 100;

    @Value("${app.threads:4}")
    private int threads = 4;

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
        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            Map<String, List<Long>> failedLinks = new ConcurrentHashMap<>();
            List<Future<?>> futures = new ArrayList<>();

            int chunkSize = (int) Math.ceil((double) batch.size() / threads);

            for (int i = 0; i < batch.size(); i += chunkSize) {
                List<LinkResponse> chunk = batch.subList(i, Math.min(i + chunkSize, batch.size()));

                futures.add(executor.submit(() -> {
                    for (LinkResponse link : chunk) {
                        try {
                            checkLinkForUpdates(link);
                        } catch (Exception e) {
                            log.error("Error checking link: {}", link.url(), e);
                            List<Long> chats = linkRepository.findChatsByUrl(link.url());

                            if (!chats.isEmpty()) {
                                failedLinks.put(link.url(), chats);
                            }
                        }
                    }
                }));
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    log.error("Thread execution failed", e);
                }
            }
            executor.shutdown();
            if (!failedLinks.isEmpty()) {
                sendErrorReport(failedLinks);
            }
        }
    }

    private void sendErrorReport(Map<String, List<Long>> failedLinks) {

        for (Map.Entry<String, List<Long>> entry : failedLinks.entrySet()) {

            String url = entry.getKey();
            List<Long> chatIds = entry.getValue();

            String message = "Ошибка при обработке ссылки:\n" + url;

            LinkUpdate update = new LinkUpdate(0L, url, message, chatIds);

            try {
                sender.send(update);
                log.info("Sent error report for {}", url);
            } catch (Exception e) {
                log.error("Failed to send error report", e);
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
                                + preview(latest.body()) + "...");
            } else {
                sendUpdate(
                        link,
                        "Новый Issue\n" + "Название: "
                                + latest.title() + "\n" + "Автор: "
                                + latest.user().login() + "\n" + "Время: "
                                + formatTime(latest.created_at()) + "\n" + "Описание: "
                                + preview(latest.body()) + "...");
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
        var questionResponse = stackOverflowClient.getQuestion(soLink.questionId());
        String questionTitle = "";

        if (questionResponse != null && !questionResponse.items().isEmpty()) {
            questionTitle = questionResponse.items().getFirst().title();
        }

        String current = String.valueOf(latest.creation_date());
        String last = lastUpdates.get(link.url());
        log.info("StackOverflow check: {}", soLink.questionId());
        log.info("Current: {}, Last: {}", current, last);

        if (last == null || !last.equals(current)) {
            sendUpdate(
                    link,
                    "Новый ответ\n" + "Вопрос: "
                            + questionTitle + "\n" + "Автор: "
                            + latest.owner().display_name() + "\n" + "Время: "
                            + formatUnixTime(latest.creation_date()) + "\n" + "Ответ: "
                            + preview(latest.body()) + "...");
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
        String clean = stripHtml(text).replaceAll("\\s+", " ").trim();

        return clean.length() > 200 ? clean.substring(0, 200) : clean;
    }

    private String stripHtml(String input) {
        if (input == null || input.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        boolean insideTag = false;

        for (char c : input.toCharArray()) {
            if (c == '<') {
                insideTag = true;
                continue;
            }
            if (c == '>') {
                insideTag = false;
                continue;
            }
            if (!insideTag) {
                result.append(c);
            }
        }

        return result.toString();
    }

    private void sendUpdate(LinkResponse link, String description) {

        List<Long> chatIds = linkRepository.findChatsByUrl(link.url());

        if (chatIds.isEmpty()) {
            return;
        }

        LinkUpdate update = new LinkUpdate(link.id(), link.url(), description, chatIds);

        try {
            sender.send(update);
            log.info("Sent update for link: {} to chats: {}", link.url(), chatIds);
        } catch (Exception e) {
            log.error("Failed to send update to bot", e);
        }
    }
}
