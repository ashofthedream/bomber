package ashes.of.bomber.sink.influx;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.events.TestCaseAfterEachEvent;
import ashes.of.bomber.flight.Iteration;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.tools.IterationResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Optional;

/**
 * Best-effort sink: writes InfluxDB line protocol over plain HTTP (stdlib; the influxdb-java dep is gone).
 * Targets the 2.x /api/v2/write endpoint (org/bucket/token).
 * shortcut: 1.x /write?db= endpoint, batching and retry are not implemented; upgrade when ships against InfluxDB 1.8 or high volume.
 */
public class InfluxDbSink implements Sink {

    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(1))
            .build();

    private final String url;
    private final String org;
    private final String bucket;
    private final String token;

    public InfluxDbSink(String url, String org, String bucket, String token) {
        this.url = url;
        this.org = org;
        this.bucket = bucket;
        this.token = token;
    }

    public InfluxDbSink(String url, String bucket) {
        this(url, "bomber", bucket, "");
    }

    @Override
    public void timeRecorded(IterationResult record) {
        Iteration it = record.iteration();
        String error = Optional.ofNullable(record.error()).map(Throwable::getMessage).orElse("");
        write(line("bomber_calls", tag("testSuite", it.test().testSuite()) + tag("testCase", it.test().testCase())
                        + tag("thread", it.thread()) + tag("label", record.label()),
                "iteration=" + it.number() + "i,elapsed=" + record.elapsed() / 1_000_000L + ",error=\"" + error.replace("\"","\\\"") + "\"", it.timestamp()));
    }

    @Override
    public void afterEach(TestCaseAfterEachEvent event) {
        String error = Optional.ofNullable(event.throwable()).map(Throwable::getMessage).orElse("");
        write(line("bomber_tests", tag("testSuite", event.testSuite()) + tag("testCase", event.testCase())
                        + tag("thread", event.worker()),
                "iteration=" + event.number() + "i,elapsed=" + event.elapsed() / 1_000_000L + ",error=\"" + error.replace("\"","\\\"") + "\"", event.timestamp()));
    }

    private static String tag(String key, String value) {
        String safe = value == null || value.isEmpty() ? "none" : value.replace(" ", "\\ ").replace(",", "\\,").replace("=", "\\=");
        return "," + key + "=" + safe;
    }

    private static String line(String measurement, String tags, String fields, Instant ts) {
        return measurement + tags + " " + fields + " " + ts.toEpochMilli();
    }

    private void write(String line) {
        try {
            var uri = URI.create(url + "/api/v2/write?org=" + enc(org) + "&bucket=" + enc(bucket) + "&precision=ms");
            var builder = HttpRequest.newBuilder(uri)
                    .header("Content-Type", "text/plain; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(line + "\n"));
            if (!token.isEmpty()) builder.header("Authorization", "Token " + token);
            HttpResponse<String> r = HTTP.send(builder.timeout(java.time.Duration.ofSeconds(2)).build(), HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() >= 300) {
                log.warn("influx write failed: {} {}", r.statusCode(), r.body());
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            log.warn("influx write failed: {}", e.getMessage());
        }
    }

    private static String enc(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}
