package ashes.of.bomber.carrier.dto.requests;

import ashes.of.bomber.flight.plan.TestFlightPlan;

import java.util.Set;

public class StartFlightRequest {
    private Set<String> carriers;
    private TestFlightPlan plan;

    public StartFlightRequest() {
    }

    public StartFlightRequest(Set<String> carriers, TestFlightPlan plan) {
        this.carriers = carriers;
        this.plan = plan;
    }

    public Set<String> carriers() {
        return carriers;
    }

    public TestFlightPlan plan() {
        return plan;
    }

    public void setCarriers(Set<String> carriers) {
        this.carriers = carriers;
    }

    // current contract key: "plan"
    public void setPlan(TestFlightPlan plan) {
        this.plan = plan;
    }

    // legacy frontend payload key "flight", still emitted by older cached bundles
    public void setFlight(TestFlightPlan plan) {
        this.plan = plan;
    }
}