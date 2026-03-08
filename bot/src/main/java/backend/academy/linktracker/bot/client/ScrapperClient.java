package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.bot.exception.LinkNotFoundException;
import backend.academy.linktracker.bot.properties.ScrapperProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class ScrapperClient {

    private static final Logger log = LoggerFactory.getLogger(ScrapperClient.class);
    private final RestTemplate restTemplate;
    private final ScrapperProperties scrapperProperties;

    public ScrapperClient(RestTemplate restTemplate, ScrapperProperties scrapperProperties) {
        this.restTemplate = restTemplate;
        this.scrapperProperties = scrapperProperties;
    }

    private String buildUrl(String path) {
        return scrapperProperties.getBaseUrl() + path;
    }

    public void registerChat(Long chatId) {
        try {
            String url = buildUrl("/tg-chat/{id}");
            restTemplate.postForObject(url, null, Void.class, chatId);
        } catch (HttpClientErrorException.Conflict e) {
            log.debug("Chat {} already registered", chatId);
        } catch (Exception e) {
            log.error("Failed to register chat {}: {}", chatId, e.getMessage());
            throw e;
        }
    }

    public void addLink(Long chatId, AddLinkRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Tg-Chat-Id", chatId.toString());

            HttpEntity<AddLinkRequest> entity = new HttpEntity<>(request, headers);
            String url = buildUrl("/links");

            restTemplate.postForObject(url, entity, Void.class);
        } catch (HttpClientErrorException.Conflict e) {
            log.info("Link already tracked for chat {}: {}", chatId, request.link());
            throw new LinkAlreadyExistsException("Link already tracked: " + request.link());
        } catch (Exception e) {
            log.error("Failed to add link for chat {}: {}", chatId, e.getMessage());
            throw e;
        }
    }

    public void removeLink(Long chatId, RemoveLinkRequest request) throws LinkNotFoundException {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Tg-Chat-Id", chatId.toString());

            HttpEntity<RemoveLinkRequest> entity = new HttpEntity<>(request, headers);
            String url = buildUrl("/links");

            restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Link not found for chat {}: {}", chatId, request.link());
            throw new LinkNotFoundException("Link not found: " + request.link());
        } catch (Exception e) {
            log.error("Failed to remove link for chat {}: {}", chatId, e.getMessage());
            throw e;
        }
    }

    public ListLinksResponse getLinks(Long chatId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Tg-Chat-Id", chatId.toString());

            HttpEntity<?> entity = new HttpEntity<>(headers);
            String url = buildUrl("/links");

            var response = restTemplate.exchange(url, HttpMethod.GET, entity, ListLinksResponse.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to get links for chat {}: {}", chatId, e.getMessage());
            throw e;
        }
    }
}
