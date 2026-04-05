package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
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
import org.mockito.ArgumentCaptor;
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

    @Test
    void shouldProcessAllLinks_inBatches() {
        String url1 = "https://github.com/test/repo1";
        String url2 = "https://github.com/test/repo2";

        LinkResponse link1 = new LinkResponse(1L, url1, List.of(), List.of());
        LinkResponse link2 = new LinkResponse(2L, url2, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link1, link2));

        when(linkRepository.findChatsByUrl(any())).thenReturn(List.of(123L));

        when(parser.parse(url1)).thenReturn(new GitHubLink("test", "repo1"));
        when(parser.parse(url2)).thenReturn(new GitHubLink("test", "repo2"));

        GithubIssueResponse issue =
            new GithubIssueResponse("title", "body", "2026-02-01T00:00:00Z", new GithubUser("user"), null);

        when(githubClient.getIssues(any(), any())).thenReturn(List.of(issue));

        service.processUpdates();

        verify(botClient, times(2)).sendUpdate(any());
    }

    @Test
    void shouldContinueProcessing_whenOneLinkFails() {
        String badUrl = "https://github.com/bad/repo";
        String goodUrl = "https://github.com/good/repo";

        LinkResponse badLink = new LinkResponse(1L, badUrl, List.of(), List.of());
        LinkResponse goodLink = new LinkResponse(2L, goodUrl, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(badLink, goodLink));

        when(linkRepository.findChatsByUrl(any())).thenReturn(List.of(123L));

        when(parser.parse(badUrl)).thenThrow(new RuntimeException("fail"));
        when(parser.parse(goodUrl)).thenReturn(new GitHubLink("good", "repo"));

        GithubIssueResponse issue =
            new GithubIssueResponse("title", "body", "2026-02-01T00:00:00Z", new GithubUser("user"), null);

        when(githubClient.getIssues(any(), any())).thenReturn(List.of(issue));

        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);

        service.processUpdates();

        verify(botClient, times(2)).sendUpdate(captor.capture());

        List<LinkUpdate> updates = captor.getAllValues();

        boolean hasNormalUpdate = updates.stream()
            .anyMatch(u -> u.description().contains("Новый Issue"));

        boolean hasErrorReport = updates.stream()
            .anyMatch(u -> u.description().contains("Ошибка при обработке ссылки"));

        assertTrue(hasNormalUpdate);
        assertTrue(hasErrorReport);
    }
    @Test
    void shouldProcessAllLinks_withMultithreading() {
        String url1 = "https://github.com/test/repo1";
        String url2 = "https://github.com/test/repo2";
        String url3 = "https://github.com/test/repo3";

        List<LinkResponse> links = List.of(
            new LinkResponse(1L, url1, List.of(), List.of()),
            new LinkResponse(2L, url2, List.of(), List.of()),
            new LinkResponse(3L, url3, List.of(), List.of())
        );

        when(linkRepository.getAllLinks()).thenReturn(links);
        when(linkRepository.findChatsByUrl(any())).thenReturn(List.of(123L));

        when(parser.parse(any())).thenReturn(new GitHubLink("test", "repo"));

        GithubIssueResponse issue =
            new GithubIssueResponse("title", "body", "2026-02-01T00:00:00Z", new GithubUser("user"), null);

        when(githubClient.getIssues(any(), any())).thenReturn(List.of(issue));

        service.processUpdates();

        verify(botClient, times(3)).sendUpdate(any());
    }
    @Test
    void shouldSendErrorOnlyToSubscribedChats() {
        String url = "https://bad-link";

        LinkResponse link = new LinkResponse(1L, url, List.of(), List.of());

        when(linkRepository.getAllLinks()).thenReturn(List.of(link));
        when(parser.parse(url)).thenThrow(new RuntimeException());

        when(linkRepository.findChatsByUrl(url)).thenReturn(List.of(123L, 456L));

        service.processUpdates();

        verify(botClient).sendUpdate(any());
    }

}
