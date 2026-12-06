package ashes.of.bomber.events;

import java.time.Instant;

public record TestCaseBeforeEachEvent(Instant timestamp, long flightId, String testSuite, String testCase) {
}
