package backend.academy.linktracker.bot.service.linkparser;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class StackOverflowLinkParserTest {
    private final StackOverflowLinkParser parser = new StackOverflowLinkParser();

    @Test
    void testValidStackOverflowLink() {

        ParsedLink result = parser.parse("https://stackoverflow.com/questions/79902224/title");

        assertNotNull(result);
    }

    @Test
    void testInvalidStackOverflowLink() {

        ParsedLink result = parser.parse("https://google.com");

        assertNull(result);
    }
}
