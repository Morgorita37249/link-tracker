package backend.academy.linktracker.bot.service.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.TrackedLinkService;
import backend.academy.linktracker.bot.service.linkparser.LinkParserService;
import backend.academy.linktracker.bot.service.linkparser.ParsedLink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LinkTrackCommandsTest {

    private TrackedLinkService linkService;
    private LinkParserService parser;
    private TrackCommand command;

    @BeforeEach
    void setup() {
        linkService = mock(TrackedLinkService.class);
        parser = mock(LinkParserService.class);

        command = new TrackCommand(linkService, parser);
    }

    @Test
    void testTrackValidLink() {

        when(parser.parse("https://github.com/user/repo")).thenReturn(mock(ParsedLink.class));

        String response = command.handle(1L, "https://github.com/user/repo");

        assertEquals("Ссылка добавлена: https://github.com/user/repo", response);

        verify(linkService).addLink(1L, "https://github.com/user/repo");
    }

    @Test
    void testTrackWithoutArgs() {

        String response = command.handle(1L, "");

        assertEquals("Использование: /track <url>", response);
    }

    @Test
    void testTrackInvalidLink() {

        when(parser.parse("invalid_link")).thenReturn(null);

        String response = command.handle(1L, "invalid_link");

        assertEquals("Ссылка некорректная или не поддерживается", response);
    }

    @Test
    void testUntrackLink() {

        TrackedLinkService service = mock(TrackedLinkService.class);
        UntrackCommand command = new UntrackCommand(service);

        String response = command.handle(1L, "https://github.com/user/repo");

        verify(service).removeLink(1L, "https://github.com/user/repo");

        assertEquals("Ссылка удалена: https://github.com/user/repo", response);
    }
}
