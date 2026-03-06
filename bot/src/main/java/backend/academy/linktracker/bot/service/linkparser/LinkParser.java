package backend.academy.linktracker.bot.service.linkparser;

public interface LinkParser {

    ParsedLink parse(String url);
}
