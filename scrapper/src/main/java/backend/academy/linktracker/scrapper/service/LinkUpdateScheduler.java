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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdateScheduler {

    private static final Logger log = LoggerFactory.getLogger(LinkUpdateScheduler.class);

    private final LinkRepository linkRepository;
    private final LinkParserService parser;
    private final GithubClient githubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotClient botClient;

    private final Map<String, String> lastUpdates = new ConcurrentHashMap<>();

    public LinkUpdateScheduler(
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

    @Scheduled(fixedDelay = 60000)
    public void checkUpdates() {
        log.info("Checking links for updates...");

        List<LinkResponse> links = linkRepository.getAllLinks();

        for (LinkResponse link : links) {
            try {
                checkLinkForUpdates(link);
            } catch (Exception e) {
                log.error("Error checking link: {}", link.url(), e);
            }
        }
    }

    private void checkLinkForUpdates(LinkResponse link) {
        ParsedLink parsed = parser.parse(link.url());

        if (parsed instanceof GitHubLink gitHubLink) {

            String owner = gitHubLink.owner();
            String repo = gitHubLink.repo();

            try {
                var response = githubClient.getRepository(owner, repo);
                String currentUpdate = response.updatedAt();

                String lastUpdate = lastUpdates.get(link.url());
                if (lastUpdate != null && !lastUpdate.equals(currentUpdate)) {
                    sendUpdate(link, "Обнаружены изменения в GitHub репозитории");
                }

                lastUpdates.put(link.url(), currentUpdate);

            } catch (Exception e) {
                log.error("Failed to fetch GitHub repo: {}/{}", owner, repo, e);
            }

        } else if (parsed instanceof StackOverflowLink stackOverflowLink) {

            long questionId = stackOverflowLink.questionId();

            try {
                var response = stackOverflowClient.getQuestion(questionId);

                if (response != null
                        && response.items() != null
                        && !response.items().isEmpty()) {

                    String currentUpdate =
                            String.valueOf(response.items().getFirst().lastActivityDate());

                    String lastUpdate = lastUpdates.get(link.url());
                    if (lastUpdate != null && !lastUpdate.equals(currentUpdate)) {
                        sendUpdate(link, "Обнаружены изменения в StackOverflow вопросе");
                    }

                    lastUpdates.put(link.url(), currentUpdate);
                }

            } catch (Exception e) {
                log.error("Failed to fetch StackOverflow question: {}", questionId, e);
            }
        }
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
