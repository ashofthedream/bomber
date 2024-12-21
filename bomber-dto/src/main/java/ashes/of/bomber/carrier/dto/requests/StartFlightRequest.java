package ashes.of.bomber.carrier.dto.requests;

import ashes.of.bomber.flight.plan.TestFlightPlan;

import java.util.Set;

public record StartFlightRequest(Set<String> carriers, TestFlightPlan plan) {
}
