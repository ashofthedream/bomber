package ashes.of.bomber.events;

import ashes.of.bomber.configuration.Settings;

import java.time.Instant;

public record TestCaseStartedEvent(Instant timestamp, long flightId, String testSuite, String testCase, Settings settings) {
}
