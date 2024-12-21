package ashes.of.bomber.atc.models;

import ashes.of.bomber.carrier.dto.events.HistogramPointDto;
import ashes.of.bomber.carrier.dto.events.SinkEvent;
import ashes.of.bomber.flight.plan.TestFlightPlan;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_HISTOGRAM;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_CASE_PROGRESS;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_FLIGHT_FINISH;
import static ashes.of.bomber.carrier.dto.events.SinkEventType.TEST_FLIGHT_START;

public class Flight {
    private volatile int carriersCount;
    private final AtomicLong carriersStarted = new AtomicLong();
    private final AtomicLong carriersFinished = new AtomicLong();

    private final long id;
    private final TestFlightPlan plan;
    private final Queue<SinkEvent> events = new PriorityQueue<>(Comparator.comparingLong(SinkEvent::getTimestamp));

    private final Map<String, FlightProgress> progressByCarrier = new ConcurrentHashMap<>();
    private final Map<String, NavigableMap<Long, HistogramPointDto>> histogramByCarrier = new ConcurrentHashMap<>();

    public Flight(long id, TestFlightPlan plan) {
        this.id = id;
        this.plan = plan;
    }

    public long getId() {
        return id;
    }

    public TestFlightPlan getPlan() {
        return plan;
    }

    public void add(SinkEvent event) {
        if (event.getType() == TEST_CASE_PROGRESS || event.getType() == TEST_CASE_HISTOGRAM) {
            return;
        }

        if (event.getType() == TEST_FLIGHT_START) {
            carriersStarted.incrementAndGet();
        }

        if (event.getType() == TEST_FLIGHT_FINISH) {
            carriersFinished.incrementAndGet();
        }

        events.add(event);
    }

    public List<SinkEvent> getEvents() {
        return List.copyOf(events);
    }

    public Map<String, FlightProgress> getProgressByCarrier() {
        return progressByCarrier;
    }

    public Map<String, NavigableMap<Long, HistogramPointDto>> getHistogramByCarrier() {
        return histogramByCarrier;
    }

    public Flight setCarriersCount(int carriersCount) {
        this.carriersCount = carriersCount;
        return this;
    }

    public boolean isOver() {
        var started = carriersStarted.get();
        return started > 0 && started == carriersFinished.get();
    }

    public void addProgress(String carrierId, FlightProgress progress) {
        this.progressByCarrier.put(carrierId, progress);
    }

    public void addHistogramPoints(String carrierId, List<HistogramPointDto> histograms) {
        var timeline = histogramByCarrier.computeIfAbsent(carrierId, k -> new ConcurrentSkipListMap<>());
        histograms
                .forEach(point -> timeline.put(point.getTimestamp(), point));
    }
}
