package ashes.of.bomber.sink;

import ashes.of.bomber.tools.IterationResult;
import ashes.of.bomber.events.EventHandler;
import ashes.of.bomber.events.TestFlightFinishedEvent;
import ashes.of.bomber.events.TestFlightStartedEvent;
import ashes.of.bomber.events.TestCaseAfterEachEvent;
import ashes.of.bomber.events.TestCaseBeforeEachEvent;
import ashes.of.bomber.events.TestCaseFinishedEvent;
import ashes.of.bomber.events.TestCaseStartedEvent;
import ashes.of.bomber.events.TestSuiteFinishedEvent;
import ashes.of.bomber.events.TestSuiteStartedEvent;

public interface Sink {

    default void configure(EventHandler handler) {
        handler .handle(IterationResult.class, this::timeRecorded)
                .handle(TestFlightStartedEvent.class, this::beforeTestFlight)
                .handle(TestSuiteStartedEvent.class, this::beforeTestSuite)
                .handle(TestCaseStartedEvent.class, this::beforeTestCase)
                .handle(TestCaseBeforeEachEvent.class, this::beforeEach)
                .handle(TestCaseAfterEachEvent.class, this::afterEach)
                .handle(TestCaseFinishedEvent.class, this::afterTestCase)
                .handle(TestSuiteFinishedEvent.class, this::afterTestSuite)
                .handle(TestFlightFinishedEvent.class, this::afterTestFlight)
        ;
    }

    /**
     * Invokes when time was recorded
     *
     * @param record call time record
     * Invokes then test app shuts down
     */
    default void timeRecorded(IterationResult record) {
    }

    /**
     * Invokes then test flight starts
     */
    default void beforeTestFlight(TestFlightStartedEvent event) {}

    /**
     * Invokes before all test cases in suite
     */
    default void beforeTestSuite(TestSuiteStartedEvent event) {}

    /**
     * Invokes before test case run
     */
    default void beforeTestCase(TestCaseStartedEvent event) {}

    /**
     * Invokes after each test case invocation
     */
    default void beforeEach(TestCaseBeforeEachEvent event) {}

    /**
     * Invokes after each test case invocation
     */
    default void afterEach(TestCaseAfterEachEvent event) {}

    /**
     * Invokes before test case run
     */
    default void afterTestCase(TestCaseFinishedEvent event) {}

    /**
     * Invokes after all tests in test suite
     */
    default void afterTestSuite(TestSuiteFinishedEvent event) {}

    /**
     * Invokes then test app shuts down
     */
    default void afterTestFlight(TestFlightFinishedEvent event) {}

}
