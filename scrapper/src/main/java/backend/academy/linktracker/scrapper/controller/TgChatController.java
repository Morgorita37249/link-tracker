package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tg-chat")
public class TgChatController {

    private final ChatRepository repository;

    public TgChatController(ChatRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/{id}")
    @RateLimiter(name = "linkController")
    public ResponseEntity<Void> register(@PathVariable Long id) {
        if (repository.exists(id)) {
            throw new ChatAlreadyExistsException("Chat already exists");
        }
        repository.add(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @RateLimiter(name = "linkController")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.exists(id)) {
            throw new ChatNotFoundException("Chat not found");
        }
        repository.remove(id);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(ChatAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleChatAlreadyExists(ChatAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(e.getMessage(), "409", e.getClass().getName(), e.getMessage(), null));
    }

    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleChatNotFound(ChatNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(e.getMessage(), "404", e.getClass().getName(), e.getMessage(), null));
    }
}
