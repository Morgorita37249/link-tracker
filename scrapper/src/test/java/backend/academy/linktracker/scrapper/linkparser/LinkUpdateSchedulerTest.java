package backend.academy.linktracker.scrapper.linkparser;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkUpdateScheduler;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.mockito.Mockito.*;

class LinkUpdateSchedulerTest {

    @Test
    void shouldRunSchedulerWithoutErrors() {

        LinkRepository repo = mock(LinkRepository.class);
        LinkParserService parser = mock(LinkParserService.class);
        GithubClient github = mock(GithubClient.class);
        StackOverflowClient stack = mock(StackOverflowClient.class);
        BotClient bot = mock(BotClient.class);

        when(repo.getAllLinks()).thenReturn(List.of(
            new LinkResponse(1L, "https://github.com/test/repo", List.of(), List.of())
        ));

        LinkUpdateScheduler scheduler =
            new LinkUpdateScheduler(repo, parser, github, stack, bot);

        scheduler.checkUpdates();

        verify(repo).getAllLinks();
    }
}
