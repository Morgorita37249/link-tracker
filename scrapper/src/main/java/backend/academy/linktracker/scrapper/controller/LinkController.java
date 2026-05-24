package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.service.LinkService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService service;

    public LinkController(LinkService service) {
        this.service = service;
    }

    @GetMapping
    @RateLimiter(name = "linkController")
    public ResponseEntity<ListLinksResponse> list(@RequestHeader(name = "Tg-Chat-Id") Long chatId) {
        try {
            ListLinksResponse response = service.listLinks(chatId);
            return ResponseEntity.ok(response);
        } catch (ChatNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @RateLimiter(name = "linkController")
    public ResponseEntity<?> add(@RequestHeader(name = "Tg-Chat-Id") Long chatId, @RequestBody AddLinkRequest request) {
        try {
            LinkResponse response = service.addLink(chatId, request);
            return ResponseEntity.ok(response);
        } catch (ChatNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            "Chat not registered", "404", e.getClass().getName(), e.getMessage(), null));
        } catch (LinkAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiErrorResponse(
                            "Link already tracked", "409", e.getClass().getName(), e.getMessage(), null));
        }
    }

    @DeleteMapping
    @RateLimiter(name = "linkController")
    public ResponseEntity<?> remove(
            @RequestHeader(name = "Tg-Chat-Id") Long chatId, @RequestBody RemoveLinkRequest request) {
        try {
            LinkResponse response = service.removeLink(chatId, request);
            return ResponseEntity.ok(response);
        } catch (ChatNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            "Chat not found", "404", e.getClass().getName(), e.getMessage(), null));
        } catch (LinkNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiErrorResponse(
                            "Link not found", "404", e.getClass().getName(), e.getMessage(), null));
        }
    }
}
