package ashes.of.bomber.example.accounts;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.builders.BarrierBuilder;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.builders.SettingsBuilder;
import ashes.of.bomber.builders.TestGroupBuilderProvider;
import ashes.of.bomber.example.accounts.client.AccountClient;
import ashes.of.bomber.example.accounts.tests.AccountControllerLoadTest;
import ashes.of.bomber.example.utils.SleepUtils;
import ashes.of.bomber.limiter.RateLimiter;
import ashes.of.bomber.sink.histogram.HistogramTimelinePrintStreamPrinter;
import ashes.of.bomber.sink.histogram.HistogramTimelineSink;
import ashes.of.bomber.sink.influx.InfluxDbSink;
import ashes.of.bomber.sink.clickhouse.ClickHouseSink;
import ashes.of.bomber.squad.zookeeper.ZookeeperBarrierBuilder;
import ashes.of.bomber.watcher.Log4jWatcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

/**
 * Example test application with some test cases built via builder
 */
public class ExampleAccountsTestApp implements TestGroupBuilderProvider {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    public static TestGroupBuilder create(String appUrl, boolean barrier) {
        return new TestGroupBuilder()
                .name("ExampleAccountsTestApp")
                .config(config -> config
                        .settings(new SettingsBuilder()
                                .setThreads(2)
                                .setSeconds(10))
                        .barrier(barrier ? new ZookeeperBarrierBuilder() : BarrierBuilder::noBarrier)
                        .limiter(new RateLimiter(10, Duration.ofSeconds(1))))
                .createSuite(AccountControllerLoadTest::create, new AccountClient(appUrl));
    }

    @Override
    public TestGroupBuilder provide() {
        var url = System.getenv().getOrDefault("BOMBER_EXAMPLE_ACCOUNTS_APP_URL", "http://localhost:8083");
        var useBarrier = System.getenv().getOrDefault("EXAMPLE_USE_BARRIER", "false");

        return create(url, Boolean.parseBoolean(useBarrier));
    }

    public static void main(String... args) {
        var builder = new ExampleAccountsTestApp().provide();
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
                .add(builder)
                .build()
                .start();

        SleepUtils.sleepQuietlyExact(1_000);
    }
}
