package ashes.of.bomber.atc.dto.flights;

import ashes.of.bomber.atc.models.FlightProgress;
import ashes.of.bomber.carrier.dto.events.HistogramPointDto;
import ashes.of.bomber.carrier.dto.events.SinkEvent;
import ashes.of.bomber.flight.plan.TestFlightPlan;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;

public class FlightDto {
    private TestFlightPlan plan;
    private List<SinkEvent> events;
    private Map<String, FlightProgress> progress;
    private Map<String, NavigableMap<Long, HistogramPointDto>> histogram;
    private int carriersCount;

    public TestFlightPlan getPlan() {
        return plan;
    }

    public FlightDto setPlan(TestFlightPlan plan) {
        this.plan = plan;
        return this;
    }

    public List<SinkEvent> getEvents() {
        return events;
    }

    public FlightDto setEvents(List<SinkEvent> events) {
        this.events = events;
        return this;
    }

    public Map<String, FlightProgress> getProgress() {
        return progress;
    }

    public FlightDto setProgress(Map<String, FlightProgress> progress) {
        this.progress = progress;
        return this;
    }

    public Map<String, NavigableMap<Long, HistogramPointDto>> getHistogram() {
        return histogram;
    }

    public FlightDto setHistogram(Map<String, NavigableMap<Long, HistogramPointDto>> histogram) {
        this.histogram = histogram;
        return this;
    }

    public int getCarriersCount() {
        return carriersCount;
    }

    public FlightDto setCarriersCount(int carriersCount) {
        this.carriersCount = carriersCount;
        return this;
    }
}
