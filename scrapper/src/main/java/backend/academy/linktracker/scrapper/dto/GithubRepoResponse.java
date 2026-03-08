package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubRepoResponse(@JsonProperty("updated_at") String updatedAt) {}
