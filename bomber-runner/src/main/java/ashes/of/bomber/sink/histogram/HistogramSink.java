package ashes.of.bomber.sink.histogram;

import ashes.of.bomber.core.Test;
import ashes.of.bomber.events.TestCaseFinishedEvent;
import ashes.of.bomber.events.TestFlightFinishedEvent;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.tools.IterationResult;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HistogramSink implements Sink {

    /**
     * Measurements by testSuite and testCase
     */
    private final Map<Test, Measurements> measurements = new ConcurrentHashMap<>();

    private final HistogramPrinter printer;

    public HistogramSink(HistogramPrinter printer) {
        this.printer = printer;
    }

    public HistogramSink() {
        this(new HistogramPrintStreamPrinter());
    }

    public void timeRecorded(IterationResult record) {
        measurements
                .computeIfAbsent(record.iteration().test(), Measurements::new)
                .add(record);
    }

    @Override
    public void afterTestCase(TestCaseFinishedEvent event) {
        var test = new Test(event.testSuite(), event.testCase());
        var m = measurements.get(test);
        if (m != null) {
            printer.print(test, m);
        }
    }

    @Override
    public void afterTestFlight(TestFlightFinishedEvent event) {
        measurements.forEach(printer::print);
        measurements.clear();
    }
}
