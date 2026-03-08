package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ListCommandTest {

    private final ScrapperClient client = Mockito.mock(ScrapperClient.class);

    private final ListCommand command = new ListCommand(client);

    @Test
    void shouldReturnEmptyMessageWhenNoLinks() {

        when(client.getLinks(1L))
            .thenReturn(new ListLinksResponse(List.of(), 0));

        String result = command.handle(1L, "");

        assertEquals("У вас нет отслеживаемых ссылок", result);
    }

    @Test
    void shouldReturnLinks() {

        var links = List.of(
            new LinkResponse(1L, "https://github.com/test/repo", List.of(), List.of())
        );

        when(client.getLinks(1L))
            .thenReturn(new ListLinksResponse(links, 1));

        String result = command.handle(1L, "");

        assertTrue(result.contains("https://github.com/test/repo"));
    }

    @Test
    void shouldFilterByTag() {

        var links = List.of(
            new LinkResponse(1L, "https://github.com/test/repo", List.of("work"), List.of()),
            new LinkResponse(2L, "https://github.com/test/repo2", List.of("home"), List.of())
        );

        when(client.getLinks(1L))
            .thenReturn(new ListLinksResponse(links, 2));

        String result = command.handle(1L, "work");

        assertTrue(result.contains("repo"));
        assertFalse(result.contains("repo2"));
    }
}
