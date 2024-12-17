package ashes.of.bomber.example.tests;

import ashes.of.bomber.Bomber;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.example.accounts.ExampleAccountsTestApp;
import ashes.of.bomber.example.users.ExampleUsersTestApp;
import ashes.of.bomber.example.utils.SleepUtils;
import ashes.of.bomber.sink.histogram.HistogramTimelinePrintStreamPrinter;
import ashes.of.bomber.sink.histogram.HistogramTimelineSink;
import ashes.of.bomber.watcher.Log4jWatcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.temporal.ChronoUnit;


public class ExampleGatewayTestApp {
    private static final Logger log = LogManager.getLogger();

    public static Bomber create(String appUrl, boolean barrier) {
        var accountsApp = ExampleAccountsTestApp.create(appUrl, barrier);
        var usersApp = ExampleUsersTestApp.create(appUrl, barrier);

        return new BomberBuilder()
                // log all times to console via log4j and HdrHistogram
                // .sink(new Log4jSink())
                .sink(new HistogramTimelineSink(ChronoUnit.SECONDS, new HistogramTimelinePrintStreamPrinter()))
                // .sink(new HistogramSink())
                .watcher(new Log4jWatcher())
                .add(usersApp)
                .add(accountsApp)
                .build();
    }


    public static void main(String... args) {
        var appUrl = System.getenv().getOrDefault("EXAMPLE_APP_URL", "http://localhost:8081");
        var useBarrier = System.getenv().getOrDefault("EXAMPLE_USE_BARRIER", "false");

        ExampleGatewayTestApp.create(appUrl, Boolean.parseBoolean(useBarrier))
                .start();

        SleepUtils.sleepQuietlyExact(1_000);
    }
}
