package ashes.of.bomber.carrier.dto.flight;

import ashes.of.bomber.flight.plan.TestFlightPlan;

import java.util.List;

public class TestFlightSnapshotDto {
    private TestFlightPlan plan;
    private TestSuiteSnapshotDto current;
    private List<WorkerSnapshotDto> workers;

    public TestFlightPlan getPlan() {
        return plan;
    }

    public TestFlightSnapshotDto setPlan(TestFlightPlan plan) {
        this.plan = plan;
        return this;
    }

    public TestSuiteSnapshotDto getCurrent() {
        return current;
    }

    public TestFlightSnapshotDto setCurrent(TestSuiteSnapshotDto current) {
        this.current = current;
        return this;
    }

    public List<WorkerSnapshotDto> getWorkers() {
        return workers;
    }

    public TestFlightSnapshotDto setWorkers(List<WorkerSnapshotDto> workers) {
        this.workers = workers;
        return this;
    }
}
