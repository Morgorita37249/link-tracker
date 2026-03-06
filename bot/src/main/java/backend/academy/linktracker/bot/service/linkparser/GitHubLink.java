package backend.academy.linktracker.bot.service.linkparser;

public record GitHubLink(String owner, String repo) implements ParsedLink {}
