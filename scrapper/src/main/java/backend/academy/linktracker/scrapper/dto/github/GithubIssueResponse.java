package backend.academy.linktracker.scrapper.dto.github;

public record GithubIssueResponse(
    String title,
    String body,
    String created_at,
    GithubUser user
) {}

