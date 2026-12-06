package ashes.of.bomber.events;

import java.time.Instant;

public record TestFlightStartedEvent(Instant timestamp, long flightId) {
}
