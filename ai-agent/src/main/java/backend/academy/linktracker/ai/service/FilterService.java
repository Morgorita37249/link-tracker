package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.FilterProperties;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FilterService {
    private static final Logger log = LoggerFactory.getLogger(FilterService.class);
    private final FilterProperties filterProperties;

    public FilterService(FilterProperties filterProperties) {
        this.filterProperties = filterProperties;
    }

    public boolean shouldProcess(RawLinkUpdate update) {
        if (containsStopWords(update.description())) {
            log.warn("Update {} filtered: contains stop words", update.id());
            return false;
        }

        if (isAuthorExcluded(update.author())) {
            log.warn("Update {} filtered: author '{}' is excluded", update.id(), update.author());
            return false;
        }

        if (!isLengthValid(update.description())) {
            log.warn("Update {} filtered: too short (min={})", update.id(), filterProperties.getMinLength());
            return false;
        }

        log.debug("Update {} passed filter", update.id());
        return true;
    }

    private boolean containsStopWords(String text) {
        if (text == null) return false;
        String lowerText = text.toLowerCase();
        return filterProperties.getStopWords().stream()
            .anyMatch(word -> lowerText.contains(word.toLowerCase()));
    }

    private boolean isAuthorExcluded(String author) {
        if (author == null) return false;
        return filterProperties.getExcludedAuthors().contains(author);
    }

    private boolean isLengthValid(String text) {
        if (text == null) return false;
        return text.length() >= filterProperties.getMinLength();
    }
}
