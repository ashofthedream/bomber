package ashes.of.bomber;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.configuration.Configuration;
import ashes.of.bomber.core.TestGroup;
import ashes.of.bomber.core.TestSuite;
import ashes.of.bomber.events.EventMachine;
import ashes.of.bomber.flight.plan.TestCasePlan;
import ashes.of.bomber.flight.plan.TestFlightPlan;
import ashes.of.bomber.flight.plan.TestSuitePlan;
import ashes.of.bomber.runner.TestFlightTask;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.snapshots.TestFlightSnapshot;
import ashes.of.bomber.threads.BomberThreadFactory;
import ashes.of.bomber.watcher.Watcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;


import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Bomber {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    @Nullable
    private volatile TestFlightTask testFlightTask;

    private final ScheduledExecutorService watcherEx = Executors.newSingleThreadScheduledExecutor(BomberThreadFactory.WATCHER_FACTORY);

    private static final Executor FLIGHT_EXECUTOR =
            Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors()), new BomberThreadFactory("flight"));

    private final EventMachine em = new EventMachine();
    private final List<Watcher> watchers;
    private final List<TestGroup> groups;

    public Bomber(List<Sink> sinks, List<Watcher> watchers, List<TestGroup> groups) {
        sinks.forEach(this::addSink);
        this.watchers = watchers;
        this.groups = groups;
    }

    public Bomber addSink(Sink sink) {
        sink.configure(em);
        return this;
    }

    public Bomber addWatcher(Watcher watcher) {
        watchers.add(watcher);
        return this;
    }

    public List<TestGroup> getTestGroups() {
        return groups;
    }

    public List<TestSuite<?>> getTestSuites() {
        return groups.stream()
                .map(TestGroup::testSuites)
                .flatMap(Collection::stream)
                .toList();
    }

    public Bomber add(Class<?> cls) {
        return add(TestGroupBuilder.create(cls));
    }

    public Bomber add(TestGroupBuilder builder) {
        return add(builder.build());
    }

    public Bomber add(TestGroup app) {
        groups.add(app);
        return this;
    }

    public void start(TestFlightPlan plan) {
        var current = testFlightTask;
        if (current != null) {
            throw new IllegalStateException("Invalid runner state: already exists for flightId: " + current.getPlan().flightId());
        }

        printTestFlightPlan(plan);

        // todo check that application isn't idle
        log.debug("Start watchers, watch every {}s", 1);
        var wfs = watchers.stream()
                .map(watcher -> watcherEx.scheduleAtFixedRate(() -> watcher.watch(getSnapshot()), 0, 1, TimeUnit.SECONDS))
                .toList();

        var task = new TestFlightTask(plan, em, groups);
        this.testFlightTask = task;

        try {
            task.run();
        } finally {
            log.debug("Stop watchers");
            wfs.forEach(wf -> wf.cancel(false));

            log.info("Flight is over");
            ThreadContext.clearAll();
            testFlightTask = null;
        }
    }

    public void start() {
        start(defaultTestFlightPlan());
    }


    public CompletableFuture<Void> startAsync(TestFlightPlan plan) {
        return CompletableFuture.runAsync(() -> start(plan), FLIGHT_EXECUTOR);
    }

    public CompletableFuture<Void> startAsync() {
        return CompletableFuture.runAsync(this::start, FLIGHT_EXECUTOR);
    }

    public void stop() {
        var task = testFlightTask;
        if (task != null) {
            task.stop();
        }
    }

    public void await() throws InterruptedException {
        var task = testFlightTask;
        if (task != null) {
            task.await();
        }
    }

    @Nullable
    @Deprecated
    public TestFlightSnapshot getSnapshot() {
        var task = testFlightTask;
        return task != null ? task.getSnapshot() : null;
    }

    private TestFlightPlan defaultTestFlightPlan() {
        var suites = getTestSuites().stream()
                .map(this::defaultTestSuitePlan)
                .toList();

        return new TestFlightPlan(System.currentTimeMillis() - 1734447600000L, suites);
    }

    private TestSuitePlan defaultTestSuitePlan(TestSuite<?> testSuite) {
        var testCases = testSuite.getTestCases().stream()
                .map(testCase -> new TestCasePlan(testCase.name(), testCase.configuration()))
                .toList();

        return new TestSuitePlan(testSuite.name(), testCases);
    }


    private static void printTestFlightPlan(TestFlightPlan flightPlan) {
        log.info("Start Test Flight: {}", flightPlan.flightId());
        flightPlan.testSuites().forEach(testSuite -> {
            testSuite.testCases().forEach(testCase -> {
                var settings = Optional.ofNullable(testCase.configuration())
                        .map(Configuration::settings)
                        .orElse(null);

                log.info(" - {}.{}, with: {}", testSuite.name(), testCase.name(), settings);
            });
        });
    }
}
