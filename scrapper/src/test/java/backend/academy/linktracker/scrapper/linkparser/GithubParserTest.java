package backend.academy.linktracker.scrapper.linkparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GithubParserTest {

    @Test
    void shouldParseGithubUrl() {

        GitHubParser parser = new GitHubParser();

        var result = parser.parse("https://github.com/user/repo");

        assertTrue(result instanceof GitHubLink);

        GitHubLink link = (GitHubLink) result;

        assertEquals("user", link.owner());
        assertEquals("repo", link.repo());
    }

    @Test
    void shouldReturnNullForInvalidUrl() {

        GitHubParser parser = new GitHubParser();

        var result = parser.parse("https://google.com");

        assertNull(result);
    }
}
