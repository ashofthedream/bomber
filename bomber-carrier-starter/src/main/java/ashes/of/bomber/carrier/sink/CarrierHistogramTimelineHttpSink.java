package ashes.of.bomber.carrier.sink;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.carrier.dto.events.HistogramPointDto;
import ashes.of.bomber.carrier.dto.events.SinkEvent;
import ashes.of.bomber.carrier.services.CarrierService;
import ashes.of.bomber.core.Test;
import ashes.of.bomber.events.TestCaseFinishedEvent;
import ashes.of.bomber.events.TestFlightFinishedEvent;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.sink.histogram.HistogramTimelineDummyPrinter;
import ashes.of.bomber.sink.histogram.HistogramTimelineSink;
import ashes.of.bomber.tools.IterationResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cloud.zookeeper.serviceregistry.ServiceInstanceRegistration;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicLong;

import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_HISTOGRAM;

@Component
public class CarrierHistogramTimelineHttpSink implements Sink {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final AtomicLong lastUpdate = new AtomicLong(0);
    private final HistogramTimelineSink sink;

    private final CarrierService carrierService;
    private final ServiceInstanceRegistration registration;

    public CarrierHistogramTimelineHttpSink(CarrierService carrierService, ServiceInstanceRegistration registration) {
        this.carrierService = carrierService;
        this.registration = registration;
        this.sink = new HistogramTimelineSink(ChronoUnit.SECONDS, new HistogramTimelineDummyPrinter());
    }

    @Override
    public void timeRecorded(IterationResult record) {
        sink.timeRecorded(record);
        var current = System.currentTimeMillis() / 1000;
        var last = lastUpdate.get();
        if (last != current && lastUpdate.compareAndSet(last, current)) {
            var it = record.iteration();
            sendHistogramByTest(record.iteration().flightId(), it.test());
        }
    }

    private void sendHistogramByTest(long flightId, Test test) {
        var timeline = sink.getTimeline(test);

        var histograms = timeline.entrySet().stream()
                .flatMap(entry -> {
                    var time = entry.getKey();
                    var measurement = entry.getValue();

                    return measurement.getHistograms().entrySet()
                            .stream()
                            .map(hae -> {

                                var h = hae.getValue().getHistogram();

                                return new HistogramPointDto()
                                        .setLabel(hae.getKey())
                                        .setTimestamp(time.toEpochMilli())
                                        .setTotalCount(h.getTotalCount())
                                        .setErrorsCount(hae.getValue().getErrorsCount())
                                        .setPercentiles(
                                                ms(h.getMinNonZeroValue()),
                                                ms(h.getValueAtPercentile(0.5)),
                                                ms(h.getValueAtPercentile(0.75)),
                                                ms(h.getValueAtPercentile(0.90)),
                                                ms(h.getValueAtPercentile(0.95)),
                                                ms(h.getValueAtPercentile(0.99)),
                                                ms(h.getValueAtPercentile(0.999)),
                                                ms(h.getMaxValue())
                                        );
                            });
                })
                .toList();

        send(new SinkEvent()
                .setId(SinkEvent.nextId())
                .setType(TEST_CASE_HISTOGRAM)
                .setTimestamp(System.currentTimeMillis())
                .setFlightId(flightId)
                .setCarrierId(registration.getServiceInstance().getId())
                .setTestSuite(test.testSuite())
                .setTestCase(test.testCase())
                .setHistograms(histograms)
        );
    }

    private static double ms(long ns) {
        return ns / 1_000_000.0;
    }

    @Override
    public void afterTestCase(TestCaseFinishedEvent event) {
        sink.afterTestCase(event);
        sendHistogramByTest(event.flightId(), new Test(event.testSuite(), event.testCase()));
    }

    @Override
    public void afterTestFlight(TestFlightFinishedEvent event) {
        sink.afterTestFlight(event);
    }

    private void send(SinkEvent event) {
        carrierService.event(event).subscribe();
    }
}
