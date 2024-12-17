package ashes.of.bomber.events;

import java.time.Instant;

public record TestFlightFinishedEvent(Instant timestamp, long flightId) {
}
