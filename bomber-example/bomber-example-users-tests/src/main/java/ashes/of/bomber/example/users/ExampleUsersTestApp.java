package ashes.of.bomber.example.users;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.annotations.LoadTestGroup;
import ashes.of.bomber.annotations.LoadTestSettings;
import ashes.of.bomber.annotations.Throttle;
import ashes.of.bomber.builders.BarrierBuilder;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.example.users.client.UsersClient;
import ashes.of.bomber.example.users.tests.UserControllerLoadTest;
import ashes.of.bomber.example.utils.SleepUtils;
import ashes.of.bomber.sink.histogram.HistogramTimelinePrintStreamPrinter;
import ashes.of.bomber.sink.histogram.HistogramTimelineSink;
import ashes.of.bomber.sink.influx.InfluxDbSink;
import ashes.of.bomber.sink.clickhouse.ClickHouseSink;
import ashes.of.bomber.squad.zookeeper.ZookeeperBarrierBuilder;
import ashes.of.bomber.watcher.Log4jWatcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.temporal.ChronoUnit;


/**
 * Example test application with some test cases built via builder and annotations
 */
@LoadTestGroup(testSuites = {
        UserControllerLoadTest.class
})
@LoadTestSettings(threads = 2)
@Throttle(time = 20)
public class ExampleUsersTestApp {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    public static TestGroupBuilder create(String appUrl, boolean barrier) {
        return TestGroupBuilder.create(ExampleUsersTestApp.class)
                .config(config -> config.barrier(barrier ? new ZookeeperBarrierBuilder() : BarrierBuilder::noBarrier))
                .provide(UsersClient.class, () -> new UsersClient(appUrl))
                ;
    }


    public static void main(String... args) {
        var url = System.getenv().getOrDefault("BOMBER_EXAMPLE_USERS_APP_URL", "http://localhost:8082");
        var useBarrier = System.getenv().getOrDefault("BOMBER_EXAMPLE_USE_BARRIER", "false");

        new BomberBuilder()
                // log all times to console via log4j and HdrHistogram
                // .sink(new Log4jSink())
                .sink(new HistogramTimelineSink(ChronoUnit.SECONDS, new HistogramTimelinePrintStreamPrinter()))
                .sink(new InfluxDbSink(
                        System.getenv().getOrDefault("BOMBER_INFLUX_URL", "http://localhost:8086"),
                        System.getenv().getOrDefault("BOMBER_INFLUX_BUCKET", "bomber"),
                        "bomber",
                        System.getenv().getOrDefault("BOMBER_INFLUX_TOKEN", "dev-token")))
                .sink(new ClickHouseSink(
                        System.getenv().getOrDefault("BOMBER_CLICKHOUSE_URL", "http://localhost:8123"),
                        System.getenv().getOrDefault("BOMBER_CLICKHOUSE_DB", "bomber")))
                // .sink(new HistogramSink())
                .watcher(new Log4jWatcher())
                .add(create(url, Boolean.parseBoolean(useBarrier)))
                .build()
                .start();

        SleepUtils.sleepQuietlyExact(1_000);
    }
}
