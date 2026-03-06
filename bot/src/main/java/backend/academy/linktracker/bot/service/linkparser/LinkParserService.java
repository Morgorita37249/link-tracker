package backend.academy.linktracker.bot.service.linkparser;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LinkParserService {
    private final List<LinkParser> parsers;

    public LinkParserService(List<LinkParser> parsers) {
        this.parsers = parsers;
    }

    public ParsedLink parse(String url) {
        for (LinkParser parser : parsers) {
            ParsedLink result = parser.parse(url);

            if (result != null) return result;
        }
        return null;
    }
}
