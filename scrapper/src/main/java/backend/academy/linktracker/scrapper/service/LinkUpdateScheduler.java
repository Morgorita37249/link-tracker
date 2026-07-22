package backend.academy.linktracker.scrapper.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LinkUpdateScheduler {

    private final LinkUpdateService service;

    public LinkUpdateScheduler(LinkUpdateService service) {
        this.service = service;
    }

    @Scheduled(fixedDelay = 60000)
    public void run() {
        service.processUpdates();
    }
}
