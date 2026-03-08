package backend.academy.linktracker.bot.client;

import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.properties.ScrapperProperties;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.client.RestTemplate;

class ScrapperClientTest {

    private final RestTemplate restTemplate = Mockito.mock(RestTemplate.class);

    private final ScrapperProperties properties = new ScrapperProperties();

    @Test
    void shouldRegisterChat() {

        properties.setBaseUrl("http://localhost:8081");

        ScrapperClient client = new ScrapperClient(restTemplate, properties);

        client.registerChat(1L);

        verify(restTemplate)
            .postForObject("http://localhost:8081/tg-chat/{id}", null, Void.class, 1L);
    }
}
