package backend.academy.linktracker.scrapper.linkparser;

public record GitHubLink(String owner, String repo) implements ParsedLink {}
