package backend.academy.linktracker.bot.service.linkparser;

public record StackOverflowLink(long questionId) implements ParsedLink {}
