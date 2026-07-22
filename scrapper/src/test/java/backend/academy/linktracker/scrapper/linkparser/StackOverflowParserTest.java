package backend.academy.linktracker.scrapper.linkparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StackOverflowParserTest {

    @Test
    void shouldParseStackOverflowUrl() {

        StackOverflowLinkParser parser = new StackOverflowLinkParser();

        var result = parser.parse("https://stackoverflow.com/questions/12345/test");

        assertTrue(result instanceof StackOverflowLink);

        StackOverflowLink link = (StackOverflowLink) result;

        assertEquals(12345, link.questionId());
    }

    @Test
    void shouldReturnNullForInvalidUrl() {

        StackOverflowLinkParser parser = new StackOverflowLinkParser();

        var result = parser.parse("https://google.com");

        assertNull(result);
    }
}
