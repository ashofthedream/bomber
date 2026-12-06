package ashes.of.bomber.atc.services;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.atc.clients.CarrierClient;
import ashes.of.bomber.atc.models.Carrier;
import ashes.of.bomber.atc.models.Flight;
import ashes.of.bomber.carrier.dto.carrier.CarrierDto;
import ashes.of.bomber.carrier.dto.requests.FlightStartedResponse;
import ashes.of.bomber.carrier.dto.requests.carrier.CarrierGetStatusResponse;
import ashes.of.bomber.carrier.dto.requests.StartFlightRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Set;


@Service
public class CarrierService {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final CarrierClient client;
    private final ReactiveDiscoveryClient discoveryClient;

    public CarrierService(CarrierClient client, ReactiveDiscoveryClient discoveryClient) {
        this.client = client;
        this.discoveryClient = discoveryClient;
    }

    public Flux<Carrier> getCarriers() {
        return discoveryClient.getInstances("bomber-carrier")
                .map(Carrier::new);
    }

    public Mono<Carrier> getCarrier(String carrierId) {
        return getCarriers()
                .filter(carrier -> carrier.getId().equals(carrierId))
                .single();
    }

    public Mono<CarrierDto> status(Carrier carrier) {
        return client.status(carrier);
    }

    public Mono<FlightStartedResponse> start(Carrier carrier, Flight flight) {
        return client.start(carrier, flight);
    }


    public void stop(Carrier carrier) {
        client.stop(carrier);
    }
}
