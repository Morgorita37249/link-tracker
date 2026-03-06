package backend.academy.linktracker.bot.service.linkparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class GitHubLinkParserTest {

    private final GitHubParser parser = new GitHubParser();

    @Test
    void testValidGitHubLink() {
        ParsedLink result = parser.parse("https://github.com/user/repo");

        assertNotNull(result);
        GitHubLink ghLink = (GitHubLink) result;
        assertEquals("user", ghLink.owner());
        assertEquals("repo", ghLink.repo());
    }

    @Test
    void testInvalidGitHubLink() {
        ParsedLink result = parser.parse("https://notgithub.com/user/repo");
        assertNull(result);
    }

    @Test
    void testIncompleteGitHubLink() {
        ParsedLink result = parser.parse("https://github.com/user");
        assertNull(result);
    }
}
