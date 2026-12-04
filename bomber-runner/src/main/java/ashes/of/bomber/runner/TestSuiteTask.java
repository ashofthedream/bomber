package ashes.of.bomber.runner;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.configuration.Configuration;
import ashes.of.bomber.core.TestCase;
import ashes.of.bomber.core.TestSuite;
import ashes.of.bomber.events.EventMachine;
import ashes.of.bomber.events.TestSuiteFinishedEvent;
import ashes.of.bomber.events.TestSuiteStartedEvent;
import ashes.of.bomber.flight.plan.TestCasePlan;
import ashes.of.bomber.flight.plan.TestSuitePlan;
import ashes.of.bomber.pool.WorkerPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

public class TestSuiteTask implements Runnable {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final TestFlightTask parent;
    private final EventMachine em;
    private final TestSuitePlan plan;
    private final TestSuite<Object> testSuite;

    private volatile ExecutorService executor;
    private volatile Instant startTime;
    private volatile Instant finishTime;

    private final List<TestCaseTask> children = new CopyOnWriteArrayList<>();

    public TestSuiteTask(TestFlightTask parent, EventMachine em, TestSuitePlan plan, TestSuite<Object> testSuite) {
        this.parent = parent;
        this.em = em;
        this.plan = plan;
        this.testSuite = testSuite;
    }

    public TestFlightTask getTestFlightTask() {
        return parent;
    }

    public TestSuitePlan getPlan() {
        return plan;
    }

    public TestSuite<Object> getTestSuite() {
        return testSuite;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getFinishTime() {
        return finishTime;
    }

    public long getFlightId() {
        return parent.getPlan().flightId();
    }

    public TestCaseTask getCurrentChild() {
        if (children.isEmpty()) {
            return null;
        }

        return children.get(children.size() - 1);
    }

    /**
     * Runs the test suite
     */
    @Override
    public void run() {
        ThreadContext.put("testSuite", testSuite.name());
        log.info("Start testSuite: {}", testSuite.name());

        log.trace("Reset before & after testSuite lifecycle methods");
        testSuite.resetBeforeAndAfterSuite();

        startTime = Instant.now();
        em.dispatch(new TestSuiteStartedEvent(startTime, getFlightId(), testSuite.name()));

        int count = determineWorkerThreadsCount();
        executor = new WorkerPool(count);

        var contexts = new CopyOnWriteArrayList<TestSuiteContextTask>();
        for (int i = 0; i < count; i++) {
            contexts.add(new TestSuiteContextTask());
        }

        try {
            callBeforeSuite(contexts);

            plan.testCases()
                    .forEach(plan -> {
                        var testCase = testSuite.getTestCase(plan.name());

                        // merge configuration
                        var merged = mergeConfiguration(plan, testCase);
                        var child = new TestCaseTask(this, executor, em, plan, testCase, contexts, merged);
                        children.add(child);
                        child.run();
                    });

            callAfterSuite(contexts);

            log.info("Finish testSuite: {}", testSuite.name());
            finishTime = Instant.now();
            em.dispatch(new TestSuiteFinishedEvent(finishTime, getFlightId(), testSuite.name()));

        } catch (Throwable throwable) {
            log.error("Run testSuite: {} failed", testSuite.name(), throwable);
        } finally {
            executor.shutdown();
            ThreadContext.remove("testSuite");
        }
    }

    private Configuration mergeConfiguration(TestCasePlan plan, TestCase<Object> testCase) {
        var initial = testCase.configuration();
        return Optional.ofNullable(plan.configuration())
                .map(actual -> new Configuration(
                        // todo get these properties from actual
                        initial.delayer(),
                        initial.limiter(),
                        initial.barrier(),
                        actual.settings()
                ))
                .orElse(initial);

    }

    private int determineWorkerThreadsCount() {
        log.debug("Determine worker threads count for test suite: {}", testSuite.name());
        return plan.testCases().stream()
                .mapToInt(testCasePlan -> {
                    var testCase = testSuite.getTestCase(testCasePlan.name());
                    var config = Optional.ofNullable(testCasePlan.configuration())
                            .orElse(testCase.configuration());

                    return config.settings().threads();
                })
                .max()
                .orElseThrow(() -> new RuntimeException("Can't determine thread count for test suite: " + testSuite.name()));
    }

    private void callBeforeSuite(List<TestSuiteContextTask> tasks) throws InterruptedException {
        log.debug("Call beforeSuite for all workers: {}", tasks.size());
        var latch = new CountDownLatch(tasks.size());

        for (var task : tasks) {
            executor.execute(() -> task.runBeforeSuite(testSuite, latch));
        }

        log.debug("Await {} workers beforeSuite", tasks.size());
        latch.await();
    }

    private void callAfterSuite(List<TestSuiteContextTask> tasks) throws InterruptedException {
        log.debug("Call afterSuite for all workers: {}", tasks.size());
        var latch = new CountDownLatch(tasks.size());

        for (var task : tasks) {
            executor.execute(() -> task.runAfterSuite(testSuite, latch));
        }

        log.debug("Await {} workers afterSuite", tasks.size());
        latch.await();
    }
}
