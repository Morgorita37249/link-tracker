package backend.academy.linktracker.scrapper.linkparser;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.NotificationSender;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkUpdateScheduler;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkUpdateSchedulerTest {

    @Test
    void shouldCallService() {

        LinkUpdateService service = mock(LinkUpdateService.class);

        LinkUpdateScheduler scheduler = new LinkUpdateScheduler(service);

        scheduler.run();

        verify(service).processUpdates();
    }

    @Test
    void shouldProcessLinks() {

        LinkRepository repo = mock(LinkRepository.class);
        LinkParserService parser = mock(LinkParserService.class);
        GithubClient github = mock(GithubClient.class);
        StackOverflowClient stack = mock(StackOverflowClient.class);
        NotificationSender bot = mock(NotificationSender.class);

        when(repo.getAllLinks()).thenReturn(List.of());

        LinkUpdateService service = new LinkUpdateService(repo, parser, github, stack, bot);

        service.processUpdates();

        verify(repo).getAllLinks();
    }
}
