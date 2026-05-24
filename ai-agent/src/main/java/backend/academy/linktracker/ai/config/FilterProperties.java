package backend.academy.linktracker.ai.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ai-agent.filtering")
public class FilterProperties {
    private List<String> stopWords = new ArrayList<>();
    private List<String> excludedAuthors = new ArrayList<>();
    private int minLength = 20;

    public List<String> getStopWords() {
        return stopWords;
    }

    public void setStopWords(List<String> stopWords) {
        this.stopWords = stopWords;
    }

    public List<String> getExcludedAuthors() {
        return excludedAuthors;
    }

    public void setExcludedAuthors(List<String> excludedAuthors) {
        this.excludedAuthors = excludedAuthors;
    }

    public int getMinLength() {
        return minLength;
    }

    public void setMinLength(int minLength) {
        this.minLength = minLength;
    }
}
