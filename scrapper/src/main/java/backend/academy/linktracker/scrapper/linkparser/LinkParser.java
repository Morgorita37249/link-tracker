package backend.academy.linktracker.scrapper.linkparser;

public interface LinkParser {

    ParsedLink parse(String url);
}
