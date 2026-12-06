package ashes.of.bomber.atc.services;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.atc.dto.events.WebSocketEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class WebSocketService {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final Sinks.Many<WebSocketEvent> sink = Sinks.many()
            .multicast()
            .onBackpressureBuffer(10);

    public Flux<WebSocketEvent> events() {
        return sink.asFlux();
    }

    public void send(WebSocketEvent event) {
        sink.tryEmitNext(event);
    }
}
