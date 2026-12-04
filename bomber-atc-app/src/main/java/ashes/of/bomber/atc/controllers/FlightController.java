package ashes.of.bomber.atc.controllers;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.atc.dto.flights.FlightDto;
import ashes.of.bomber.carrier.dto.requests.FlightStartedResponse;
import ashes.of.bomber.atc.models.Flight;
import ashes.of.bomber.atc.services.CarrierService;
import ashes.of.bomber.atc.services.FlightService;
import ashes.of.bomber.carrier.dto.requests.StartFlightRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import java.util.Map;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping
public class FlightController {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final CarrierService carrierService;
    private final FlightService flightService;

    public FlightController(CarrierService carrierService, FlightService flightService) {
        this.carrierService = carrierService;
        this.flightService = flightService;
    }

    @PostMapping("/atc/flights/stop")
    public Mono<Void> stopAll() {
        return flightService.stopAll();
    }

    @PostMapping("/atc/flights/all")
    public Mono<List<FlightDto>> listAll(@RequestBody(required = false) Map<String, Object> ignored) {
        return flightService.getFlights()
                .map(this::toDto)
                .collectList();
    }

    @RequestMapping("/atc/flights/active")
    public Mono<FlightDto> getActive() {
        return flightService.getActive()
                .map(this::toDto);
    }

    @RequestMapping("/atc/flights/{flightId}")
    public Mono<FlightDto> getFlight(@PathVariable("flightId") long flightId) {
        return flightService.getFlight(flightId)
                .map(this::toDto);
    }

    // start with flight plan
    @PostMapping("/atc/flights/start")
    public Mono<FlightStartedResponse> start(@RequestBody StartFlightRequest request) {
        log.debug("start all flights on all active carriers");

        var plan = request.plan();
        if (plan == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "start request must carry a plan");
        }
        var flight = flightService.startFlight(plan);
        return carrierService.getCarriers()
                .filter(carrier -> request.carriers().isEmpty() || request.carriers().contains(carrier.getId()))
                .flatMap(carrier -> carrierService.start(carrier, flight))
                .collectList()
                .map(flights -> {
                    flight.setCarriersCount(flights.size());
                    var flightIds = flights.stream()
                            .map(FlightStartedResponse::id)
                            .distinct()
                            .toList();

                    if (flightIds.size() > 1) {
                        log.warn("Non unique flights started: {}", flightIds);
                    }

                    var flightId = flightIds.stream()
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("No flights started"));

                    return new FlightStartedResponse(flightId);
                });
    }

    private FlightDto toDto(Flight flight) {
        return new FlightDto()
                .setPlan(flight.getPlan())
                .setEvents(flight.getEvents())
                .setCarriersCount(flight.getCarriersCount())
                .setProgress(flight.getProgressByCarrier())
                .setHistogram(flight.getHistogramByCarrier());
    }
}
