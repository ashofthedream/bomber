package ashes.of.bomber.events;

import javax.annotation.Nullable;
import java.time.Instant;

public record TestCaseAfterEachEvent(Instant timestamp, long flightId, String testSuite, String testCase, String worker, long number, long elapsed, @Nullable Throwable throwable) {
}
