package backend.academy.linktracker.scrapper.dto.stackoverflow;

public record Answer(
    String body,
    long creation_date,
    Owner owner
) {}
