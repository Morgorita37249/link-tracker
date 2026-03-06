package backend.academy.linktracker.bot.service.linkparser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class StackOverflowLinkParser implements LinkParser {

    private static final Pattern PATTERN = Pattern.compile("https://stackoverflow.com/questions/(\\d+)(/.*)?");

    @Override
    public ParsedLink parse(String url) {
        Matcher matcher = PATTERN.matcher(url);

        if (!matcher.matches()) {
            return null;
        }
        long id = Long.parseLong(matcher.group(1));

        return new StackOverflowLink(id);
    }
}
