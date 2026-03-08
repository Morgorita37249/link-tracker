package backend.academy.linktracker.scrapper.linkparser;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LinkParserServiceTest {

    @Test
    void shouldParseGithubLink() {

        var service = new LinkParserService(
            List.of(new GitHubParser(), new StackOverflowLinkParser())
        );

        var result = service.parse("https://github.com/test/repo");

        assertTrue(result instanceof GitHubLink);
    }

    @Test
    void shouldParseStackOverflowLink() {

        var service = new LinkParserService(
            List.of(new GitHubParser(), new StackOverflowLinkParser())
        );

        var result = service.parse("https://stackoverflow.com/questions/123/test");

        assertTrue(result instanceof StackOverflowLink);
    }

    @Test
    void shouldReturnNullIfNoParserMatches() {

        var service = new LinkParserService(
            List.of(new GitHubParser(), new StackOverflowLinkParser())
        );

        var result = service.parse("https://google.com");

        assertNull(result);
    }
}
