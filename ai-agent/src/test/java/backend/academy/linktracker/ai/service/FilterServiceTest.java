package backend.academy.linktracker.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.ai.config.FilterProperties;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FilterServiceTest {

    private FilterService filterService;
    private FilterProperties filterProperties;

    @BeforeEach
    void setUp() {
        filterProperties = new FilterProperties();
        filterProperties.setStopWords(List.of("spam", "ads", "promo", "viagra"));
        filterProperties.setExcludedAuthors(List.of("bot-user", "spam-bot", "blocked-user"));
        filterProperties.setMinLength(20);
        filterService = new FilterService(filterProperties);
    }

    @Test
    void shouldFilterByStopWord() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "This message contains spam word", "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldFilterByAnyStopWord() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Check this promo offer", "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldFilterStopWordCaseInsensitive() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "This message contains SPAM in uppercase", "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldFilterByExcludedAuthor() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Normal message content", "bot-user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldFilterByAnyExcludedAuthor() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Normal message content", "spam-bot", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldFilterByMinLength() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Very short", "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }

    @Test
    void shouldAcceptExactMinLength() {
        String text = "x".repeat(20);
        RawLinkUpdate update = new RawLinkUpdate(1L, text, "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isTrue();
    }

    @Test
    void shouldPassValidUpdate() {
        String text = "This is a very long valid message that definitely passes all filter criteria";
        RawLinkUpdate update = new RawLinkUpdate(1L, text, "valid-user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isTrue();
    }

    @Test
    void shouldHandleNullAuthor() {
        String text = "Valid message content without author";
        RawLinkUpdate update = new RawLinkUpdate(1L, text, null, List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isTrue();
    }

    @Test
    void shouldFilterNullDescription() {
        RawLinkUpdate update = new RawLinkUpdate(1L, null, "user", List.of(123L));

        boolean result = filterService.shouldProcess(update);

        assertThat(result).isFalse();
    }
}
