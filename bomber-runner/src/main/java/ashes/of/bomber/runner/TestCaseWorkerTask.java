package ashes.of.bomber.runner;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.core.Test;
import ashes.of.bomber.events.EventMachine;
import ashes.of.bomber.flight.Iteration;
import ashes.of.bomber.snapshots.TestCaseWorkerSnapshot;
import ashes.of.bomber.events.TestCaseAfterEachEvent;
import ashes.of.bomber.events.TestCaseBeforeEachEvent;
import ashes.of.bomber.tools.Tools;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import javax.annotation.Nullable;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

public class TestCaseWorkerTask implements Runnable {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final TestCaseTask parent;

    @Nullable
    private final Object context;

    private final EventMachine em;
    private final AtomicLong itSeq = new AtomicLong();
    private final AtomicLong expectedRecordsCount = new AtomicLong();
    private final AtomicLong caughtRecordsCount = new AtomicLong();
    private final AtomicLong iterationsCount = new AtomicLong();
    private final AtomicLong errorsCount = new AtomicLong();
    private volatile boolean finished = false;

    public TestCaseWorkerTask(TestCaseTask parent, @Nullable Object context, EventMachine em) {
        this.parent = parent;
        this.context = context;
        this.em = em;
    }

    public long getIterationsCount() {
        return iterationsCount.get();
    }

    public Iteration createIteration() {
        String threadName = Thread.currentThread().getName();
        var test = new Test(parent.getTestSuite().name(), parent.getTestCase().name());

        return new Iteration(
                parent.getFlightId(),
                itSeq.get(),
                threadName,
                Instant.now(),
                test);
    }


    public long getErrorsCount() {
        return errorsCount.get();
    }


    public void addSuccess() {
        iterationsCount.incrementAndGet();
    }

    public void addError() {
        iterationsCount.incrementAndGet();
        errorsCount.incrementAndGet();
        parent.addError();
    }

    public long getExpectedRecordsCount() {
        return expectedRecordsCount.get();
    }

    public void addExpectedCount(long count) {
        expectedRecordsCount.addAndGet(count);
    }


    public long getCaughtRecordsCount() {
        return caughtRecordsCount.get();
    }

    public void addCaughtCount(long count) {
        caughtRecordsCount.addAndGet(count);
    }

    public BooleanSupplier createCondition() {
        var condition = parent.getCondition();
        return () -> condition.getAsBoolean() && checkTime() && !finished;
    }

    private boolean checkTime() {
        var settings = parent.getConfiguration().settings();
        var elapsed = System.currentTimeMillis() - parent.getStartTime().toEpochMilli();
        return settings.duration().toMillis() >= elapsed;
    }

    public void awaitStart(int seconds) {
        parent.getFinishLatch().register();
        parent.getStartLatch().countDown();

        try {
            log.trace("Await other workers to start testСase: {}", parent.getTestCase().name());
            if (!parent.getStartLatch().await(seconds, TimeUnit.SECONDS))
                log.warn("After 60s of waiting, worker started without all other workers (this isn't acceptable situation)");

        } catch (Throwable th) {
            log.warn("Run testCase: {} failed", parent.getTestCase().name(), th);
        }
    }

    public void finish() {
        parent.getFinishLatch().arrive();
        finished = true;
    }

    public TestCaseWorkerSnapshot getSnapshot() {
        return new TestCaseWorkerSnapshot(
                Thread.currentThread().getName(),
                getIterationsCount(),
                getErrorsCount(),
                getExpectedRecordsCount(),
                getCaughtRecordsCount()
        );
    }



    @Override
    public void run() {
        var testCase = parent.getTestCase();
        var testSuite = parent.getTestSuite();

        ThreadContext.put("flightId", String.valueOf(parent.getFlightId()));
        ThreadContext.put("testSuite", testSuite.name());
        ThreadContext.put("testCase", testCase.name());

        var config = parent.getConfiguration();
        var limiter = config.limiter().get();
        var delayer = config.delayer().get();
        var barrier = config.barrier();

        awaitStart(60);

        testSuite.beforeCase(context);

        var test = new Test(testSuite.name(), testCase.name());
        log.trace("Try start testCase -> barrier enter");
        barrier.enter(test);

        log.info("Start testCase: {}", testCase.name());
        var condition = createCondition();
        while (condition.getAsBoolean()) {
            delayer.delay();

            if (!limiter.await())
                throw new RuntimeException("Limiter await failed");

            if (parent.needUpdate()) {
                var totalCount = parent.getIterationsCount();
                var settings = config.settings();
                log.debug("Current progress. total iterations count: {}, remain count: {}, errors count: {}, remain time: {}ms",
                        totalCount,
                        settings.iterations() - totalCount,
                        parent.getErrorCount(),
                        settings.duration().toMillis() - (System.currentTimeMillis() - parent.getStartTime().toEpochMilli())
                );
            }

            var it = createIteration();
            testSuite.beforeEach(it, context);

            em.dispatch(new TestCaseBeforeEachEvent(it.timestamp(), it.flightId(), it.test().testSuite(), it.test().testCase()));

            var tools = new Tools(it, record -> {
                em.dispatch(record);
                addCaughtCount(1);

                if (record.success()) addSuccess();
                else addError();
            });

            var stopwatch = tools.stopwatch();
            try {
                // test
                testCase.method().run(context, tools);

                if (!testCase.async())
                    stopwatch.success();

                long expected = tools.getStopwatchCount() - (testCase.async() ? 1 : 0);
                addExpectedCount(expected);
                em.dispatch(new TestCaseAfterEachEvent(
                        it.timestamp(),
                        it.flightId(),
                        it.test().testSuite(),
                        it.test().testCase(),
                        it.thread(),
                        it.number(),
                        stopwatch.elapsed(),
                        null
                ));
            } catch (Throwable th) {
                if (!testCase.async())
                    stopwatch.fail(th);

                em.dispatch(new TestCaseAfterEachEvent(
                        it.timestamp(),
                        it.flightId(),
                        it.test().testSuite(),
                        it.test().testCase(),
                        it.thread(),
                        it.number(),
                        stopwatch.elapsed(),
                        th
                ));

                log.warn("Call testCase: {} failed, it: {}", testCase.name(), it, th);
            }

            testSuite.afterEach(it, context);
        }

        log.debug("Finished testCase, total its: {}, expected records: {}, caught records: {}, errors; {}",
                getIterationsCount(), getExpectedRecordsCount(), getCaughtRecordsCount(), getErrorsCount());

        try {
            // just wait a second, for async events
            log.debug("Just, wait a second... sink may receive some async events");
            Thread.sleep(1000);

            int awaitCount = 14;
            long expectedCount = getExpectedRecordsCount();
            while (expectedCount > getCaughtRecordsCount() && awaitCount-- > 0) {
                log.debug("Oh, wait a second... caught records: {} is less than expected: {}",
                        getCaughtRecordsCount(), expectedCount);

                Thread.sleep(1000);
            }

            if (expectedCount != getCaughtRecordsCount()) {
                log.info("No more time to wait, not all records were fetched {} of {}. Results may be invalid.",
                        getCaughtRecordsCount(), expectedCount);
            }
        } catch (Exception e) {
            log.warn("Something is wrong", e);
        }

        log.trace("Try finish testCase -> barrier leave");
        barrier.leave(test);

        testSuite.afterCase(context);

        log.debug("Finish testCase: {}", testCase.name());
        finish();
        ThreadContext.clearAll();
    }
}
