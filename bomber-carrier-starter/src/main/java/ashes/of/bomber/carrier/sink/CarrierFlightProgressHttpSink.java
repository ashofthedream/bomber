package ashes.of.bomber.carrier.sink;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.Bomber;
import ashes.of.bomber.carrier.dto.events.SinkEvent;
import ashes.of.bomber.carrier.mappers.TestFlightMapper;
import ashes.of.bomber.carrier.services.CarrierService;
import ashes.of.bomber.events.TestFlightFinishedEvent;
import ashes.of.bomber.events.TestFlightStartedEvent;
import ashes.of.bomber.events.TestCaseAfterEachEvent;
import ashes.of.bomber.events.TestCaseFinishedEvent;
import ashes.of.bomber.events.TestCaseStartedEvent;
import ashes.of.bomber.events.TestSuiteFinishedEvent;
import ashes.of.bomber.events.TestSuiteStartedEvent;
import ashes.of.bomber.sink.Sink;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cloud.zookeeper.serviceregistry.ServiceInstanceRegistration;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_FINISH;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_PROGRESS;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_START;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_FLIGHT_FINISH;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_FLIGHT_START;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_SUITE_FINISH;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_SUITE_START;

@Component
public class CarrierFlightProgressHttpSink implements Sink {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final CarrierService carrierService;
    private final ServiceInstanceRegistration registration;
    private final Bomber bomber;

    private final AtomicLong lastUpdate = new AtomicLong(0);

    public CarrierFlightProgressHttpSink(CarrierService carrierService, ServiceInstanceRegistration registration, Bomber bomber) {
        this.carrierService = carrierService;
        this.registration = registration;
        this.bomber = bomber;
    }

    @Override
    public void beforeTestFlight(TestFlightStartedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_FLIGHT_START)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId()));
    }

    @Override
    public void afterTestFlight(TestFlightFinishedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_FLIGHT_FINISH)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId()));
    }

    @Override
    public void beforeTestSuite(TestSuiteStartedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_SUITE_START)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId())
                .setTestSuite(event.testSuite()));
    }

    @Override
    public void afterEach(TestCaseAfterEachEvent event) {
        var current = System.currentTimeMillis() / 1000;
        var last = lastUpdate.get();
        if (last != current && lastUpdate.compareAndSet(last, current)) {
            var state = TestFlightMapper.toDto(bomber.getSnapshot());
            send(new SinkEvent()
                    .setId(SinkEvent.nextId())
                    .setType(TEST_CASE_PROGRESS)
                    .setTimestamp(Instant.now().toEpochMilli())
                    .setCarrierId(registration.getServiceInstance().getId())
                    .setFlightId(event.flightId())
                    .setTestSuite(event.testSuite())
                    .setTestCase(event.testCase())
                    .setSnapshot(state)
            );
        }
    }

    @Override
    public void beforeTestCase(TestCaseStartedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_CASE_START)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId())
                .setTestSuite(event.testSuite())
                .setTestCase(event.testCase())
        );
    }

    @Override
    public void afterTestCase(TestCaseFinishedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_CASE_FINISH)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId())
                .setTestSuite(event.testSuite())
                .setTestCase(event.testCase())
        );
    }

    @Override
    public void afterTestSuite(TestSuiteFinishedEvent event) {
        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_SUITE_FINISH)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTimestamp(event.timestamp().toEpochMilli())
                .setFlightId(event.flightId())
                .setTestSuite(event.testSuite())
        );
    }

    private void send(SinkEvent event) {
        carrierService.event(event).subscribe();
    }
}