package backend.academy.linktracker.bot.service.linkparser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class GitHubParser implements LinkParser {

    private static final Pattern PATTERN = Pattern.compile("https://github.com/([^/]+)/([^/]+)");

    @Override
    public ParsedLink parse(String url) {
        Matcher matcher = PATTERN.matcher(url);

        if (!matcher.matches()) {
            return null;
        }

        String owner = matcher.group(1);
        String repo = matcher.group(2);

        return new GitHubLink(owner, repo);
    }
}
