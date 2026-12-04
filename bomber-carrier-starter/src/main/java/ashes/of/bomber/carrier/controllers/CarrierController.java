package ashes.of.bomber.carrier.controllers;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.Bomber;
import ashes.of.bomber.carrier.dto.flight.TestGroupDto;
import ashes.of.bomber.carrier.dto.requests.FlightStartedResponse;
import ashes.of.bomber.carrier.dto.requests.carrier.CarrierGetStatusResponse;
import ashes.of.bomber.carrier.dto.requests.carrier.CarrierStartFlightRequest;
import ashes.of.bomber.carrier.mappers.TestSuiteGroupMapper;
import ashes.of.bomber.carrier.services.CarrierService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;


@RestController
public class CarrierController {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final Bomber bomber;
    private final CarrierService carrierService;

    public CarrierController(Bomber bomber, CarrierService carrierService) {
        this.bomber = bomber;
        this.carrierService = carrierService;
    }

    @GetMapping("/carrier/status")
    public CarrierGetStatusResponse getCarrierStatus() {
        log.debug("get carrier status");

        var registration = carrierService.getRegistration();

        var groups = bomber.getTestGroups()
                .stream()
                .map(TestSuiteGroupMapper::toDto)
                .toList();

        var testSuites = groups.stream()
                .map(TestGroupDto::testSuites)
                .flatMap(Collection::stream)
                .toList();

        return new CarrierGetStatusResponse(registration.getInstanceId(), groups, testSuites);
    }

    @PostMapping("/carrier/flight/start")
    public FlightStartedResponse start(@RequestBody CarrierStartFlightRequest request) {
        log.info("start flight by request: {}", request);

        // todo this is ok, but more it should be more clear
        if (request.plan().testSuites() == null) {
            bomber.startAsync();
        }
        else {
            bomber.startAsync(request.plan());
        }
        return new FlightStartedResponse(request.plan().flightId());
    }

    @PostMapping("/carrier/flight/stop")
    public ResponseEntity<?> stop() {
        log.info("stop flight on carrier");
        bomber.stop();

        return ResponseEntity.ok().build();
    }
}
