package ashes.of.bomber.atc.clients;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.atc.models.Carrier;
import ashes.of.bomber.atc.models.Flight;
import ashes.of.bomber.carrier.dto.carrier.CarrierDto;
import ashes.of.bomber.carrier.dto.requests.FlightStartedResponse;
import ashes.of.bomber.carrier.dto.requests.carrier.CarrierGetStatusResponse;
import ashes.of.bomber.carrier.dto.requests.carrier.CarrierStartFlightRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;


@Component
public class CarrierClient {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final WebClient webClient = WebClient.builder()
            .build();

    public Mono<CarrierDto> status(Carrier carrier) {
        URI uri = carrier.getInstance().getUri();
        return webClient.get()
                .uri(uri + "/carrier/status")
                .retrieve()
                .bodyToMono(CarrierGetStatusResponse.class)
                .map(response -> toCarrier(carrier, response))
                .onErrorContinue((throwable, o) -> log.warn("Can't get status of carrier: {}", carrier.getId(), throwable));
    }

    public Mono<FlightStartedResponse> start(Carrier carrier, Flight flight) {
        URI uri = carrier.getInstance().getUri();
        var request = new CarrierStartFlightRequest(flight.getPlan());

        return webClient.post()
                .uri(uri + "/carrier/flight/start")
                .body(BodyInserters.fromValue(request))
                .retrieve()
                .bodyToMono(FlightStartedResponse.class)
                .onErrorContinue((throwable, o) -> log.warn("Can't start flight on carrier: {}", carrier.getId(), throwable));
    }


    public void stop(Carrier carrier) {
        URI uri = carrier.getInstance().getUri();
        webClient.post()
                .uri(uri + "/carrier/flight/stop")
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                        response -> log.debug("application on carrier: {} started", carrier.getId()),
                        throwable -> log.warn("application on carrier: {} hasn't started", carrier.getId(), throwable));
    }


    private CarrierDto toCarrier(Carrier carrier, CarrierGetStatusResponse response) {
        return new CarrierDto()
                .setId(carrier.getId())
                .setTestGroups(response.testGroups())
                .setTestSuites(response.testSuites())
                .setUri(carrier.getInstance().getUri());
    }
}
