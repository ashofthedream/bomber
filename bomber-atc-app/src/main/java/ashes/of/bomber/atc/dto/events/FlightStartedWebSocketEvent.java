package ashes.of.bomber.atc.dto.events;

import ashes.of.bomber.flight.plan.TestFlightPlan;

public record FlightStartedWebSocketEvent(TestFlightPlan plan) implements WebSocketEvent {

    @Override
    public WebSocketEventType type() {
        return WebSocketEventType.ACTIVE_FLIGHT_STARTED;
    }
}
