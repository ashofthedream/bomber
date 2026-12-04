package ashes.of.bomber.example.users;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.Bomber;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.flight.plan.TestCasePlan;
import ashes.of.bomber.flight.plan.TestFlightPlan;
import ashes.of.bomber.flight.plan.TestSuitePlan;
import ashes.of.bomber.sink.histogram.HistogramTimelinePrintStreamPrinter;
import ashes.of.bomber.sink.histogram.HistogramTimelineSink;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.temporal.ChronoUnit;
import java.util.List;

import static ashes.of.bomber.utils.Sleep.sleepQuietlyAround;

public class HistogramSinkTest {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    public static long seq = -1;

    public static void main(String... args) {
        var appA = new TestGroupBuilder()
                .name("exampleA")
                .config(config -> config
                        .settings(settings -> settings
                                .setThreads(1)
                                .setSeconds(3)
                                .setIterations(1_000_000_000)
                        ))
                .createSuite(a -> a
                        .name("TestSuiteA")
                        .testCase("A_Sync", (suite, tools) -> {
//                            seq++;
                            sleepQuietlyAround(10);
                        })
                        .asyncTestCase("A_Async", (suite, tools) -> {
                            var stopwatch = tools.stopwatch("");
                            sleepQuietlyAround(10);
                            stopwatch.success();
                        })
                )
                .createSuite(b -> b
                        .name("TestSuiteB")
//                        .config(config -> config
//                                .settings(settings -> settings
//                                        .setThreadsCount(2)
//                                        .setSeconds(5)
//                                        .setThreadIterationsCount(20)
//                                        .setTotalIterationsCount(40)))
                        .testCase(builder -> builder
                                .name("B_Sync")
//                                .config(config -> config
//                                        .settings(settings -> settings
//                                                .setThreadsCount(1)
//                                                .setSeconds(1)
//                                                .setThreadIterationsCount(50)
//                                                .setTotalIterationsCount(100)))
                                .test((suite, tools) -> {
                                    sleepQuietlyAround(10);
                                })
                        )
                        .asyncTestCase("B_Async", (suite, tools) -> {
                            var stopwatch = tools.stopwatch();
//                            var labeled = tools.stopwatch("Some Label");
//                            sleepQuietlyAround(70);
//                            labeled.success();
                            sleepQuietlyAround(10);
                            stopwatch.success();
                        })
                );

        var appB = new TestGroupBuilder()
                .name("exampleB")
                .config(config -> config
                        .settings(settings -> settings
                                .setThreads(1)
                                .setSeconds(10)
                                .setIterations(1_000_000_000)
                        ))
//                .sink(new HistogramSink())
//                .watcher(1000, new Log4jWatcher())
                .createSuite(a -> a
                                .name("TestSuiteC")
                                .testCase("C_Sync", (suite, tools) -> {
                                    sleepQuietlyAround(10);
                                })
                                .asyncTestCase("C_Async", (suite, tools) -> {
                                    var stopwatch = tools.stopwatch("");
                                    sleepQuietlyAround(10);
                                    stopwatch.success();
                                })
                );


        log.warn("app.start()");
        Bomber bomber = new BomberBuilder()
                .sink(new HistogramTimelineSink(ChronoUnit.SECONDS, new HistogramTimelinePrintStreamPrinter()))
                .add(appA)
                .add(appB)
                .build();


        bomber.start();
        if (true) return;
//        var report = app.start();

        bomber.start(
                new TestFlightPlan(1L, List.of(
                                new TestSuitePlan("TestSuiteA", List.of(
                                        new TestCasePlan("A_Sync", null)
                                ))
                ))
        );
//                .start(new FlightPlan(1, List.of(
//                                new TestSuitePlan("TestSuiteA", List.of(
//                                        new TestCasePlan("A_Async", null, new SettingsBuilder().setSeconds(10).setThreadsCount(4).build())
//                                )),
//                                new TestSuitePlan("TestSuiteB", List.of(
//                                        new TestCasePlan("B_Sync", null, new SettingsBuilder().setSeconds(10).setThreadsCount(4).build()),
//                                        new TestCasePlan("B_Sync", null, new SettingsBuilder().setSeconds(10).setThreadsCount(4).build())
//                                ))
//                        ))
//                );



        System.out.println(seq);
        sleepQuietlyAround(20_000);
    }

}
