package backend.academy.linktracker.scrapper.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubUser;
import backend.academy.linktracker.scrapper.dto.stackoverflow.Answer;
import backend.academy.linktracker.scrapper.dto.stackoverflow.Owner;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackOverflowAnswersResponse;
import backend.academy.linktracker.scrapper.linkparser.GitHubLink;
import backend.academy.linktracker.scrapper.linkparser.LinkParserService;
import backend.academy.linktracker.scrapper.linkparser.StackOverflowLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateServiceTest {

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private LinkParserService parser;

    @Mock
    private GithubClient githubClient;

    @Mock
    private StackOverflowClient stackOverflowClient;

    @Mock
    private BotClient botClient;

    @InjectMocks
    private LinkUpdateService service;

    @Test
    void shouldDetectUpdate_whenGitHubDataChanged() {
        String url = "https://github.com/test/repo";

        LinkResponse link = new LinkResponse(1L, url, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(linkRepository.findChatsByUrl(url)).thenReturn(List.of(123L));

        when(parser.parse(url)).thenReturn(new GitHubLink("test", "repo"));

        GithubIssueResponse issue =
                new GithubIssueResponse("title", "body", "2026-02-01T00:00:00Z", new GithubUser("user"), null);

        when(githubClient.getIssues(any(), any())).thenReturn(List.of(issue));

        service.processUpdates();

        verify(botClient).sendUpdate(any());
    }

    @Test
    void shouldNotSendUpdate_whenNoChanges() {
        String url = "https://github.com/test/repo";

        LinkResponse link = new LinkResponse(1L, url, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(linkRepository.findChatsByUrl(url)).thenReturn(List.of(123L));

        when(parser.parse(url)).thenReturn(new GitHubLink("test", "repo"));

        GithubIssueResponse issue =
                new GithubIssueResponse("title", "body", "2026-01-01T00:00:00Z", new GithubUser("user"), null);

        when(githubClient.getIssues(any(), any())).thenReturn(List.of(issue));

        service.processUpdates();
        service.processUpdates();

        verify(botClient, times(1)).sendUpdate(any());
    }

    @Test
    void shouldDetectUpdate_whenStackOverflowDataChanged() {
        String url = "https://stackoverflow.com/questions/1";

        LinkResponse link = new LinkResponse(1L, url, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(linkRepository.findChatsByUrl(url)).thenReturn(List.of(123L));

        when(parser.parse(url)).thenReturn(new StackOverflowLink(1L));

        var answer = new Answer(
            "body",
            2L,
            new Owner("user")
        );

        var response = new StackOverflowAnswersResponse(List.of(answer));

        when(stackOverflowClient.getAnswers(1L)).thenReturn(response);

        service.processUpdates();

        verify(botClient).sendUpdate(any());
    }

    @Test
    void shouldNotSendUpdate_whenStackOverflowDataNotChanged() {
        String url = "https://stackoverflow.com/questions/1";

        LinkResponse link = new LinkResponse(1L, url, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(linkRepository.findChatsByUrl(url)).thenReturn(List.of(123L));

        when(parser.parse(url)).thenReturn(new StackOverflowLink(1L));

        var answer = new Answer(
            "body",
            2L,
            new Owner("user")
        );

        var response = new StackOverflowAnswersResponse(List.of(answer));

        when(stackOverflowClient.getAnswers(1L)).thenReturn(response);

        service.processUpdates();
        service.processUpdates();

        verify(botClient, times(1)).sendUpdate(any());
    }
}
