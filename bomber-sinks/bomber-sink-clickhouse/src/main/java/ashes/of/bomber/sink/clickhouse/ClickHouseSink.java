package ashes.of.bomber.sink.clickhouse;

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
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Best-effort sink: writes each call / test result as one JSONEachRow row into ClickHouse over its HTTP interface.
 * No new dependencies: java.net.http is stdlib since Java 11 (project targets 21).
 *
 * DDL the tables once, e.g.:
 *   CREATE TABLE bomber.bomber_calls (flight_id Int64, ts DateTime, test_suite String, test_case String, thread String, label String, iteration Int64, elapsed_ms Int64, error String)
 *     ENGINE = MergeTree ORDER BY (test_suite, test_case, ts);
 *   CREATE TABLE bomber.bomber_tests ... same columns ...
 *
 * shortcut: one synchronous HTTP request per record, no batching/buffering; upgrade to buffered+async when a flight produces >hundreds of records/sec.
 */
public class ClickHouseSink implements Sink {

    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(1))
            .build();

    private final String url;
    private final String database;
    private final String callsTable;
    private final String testsTable;
    private final String authHeader;

    public ClickHouseSink(String url, String database) {
        this(url, database, "bomber_calls", "bomber_tests", null, null);
    }

    public ClickHouseSink(String url, String database, String callsTable, String testsTable, String user, String password) {
        this.url = url;
        this.database = database;
        this.callsTable = callsTable;
        this.testsTable = testsTable;
        this.authHeader = (user != null && password != null)
                ? "Basic " + java.util.Base64.getEncoder().encodeToString((user + ":" + password).getBytes())
                : null;
    }

    @Override
    public void timeRecorded(IterationResult record) {
        Iteration it = record.iteration();
        String error = Optional.ofNullable(record.error()).map(Throwable::getMessage).orElse("");
        write(callsTable, row(it.flightId(), it.timestamp(), it.test().testSuite(), it.test().testCase(),
                it.thread(), record.label(), it.number(), record.elapsed() / 1_000_000L, error, error.isEmpty()));
    }

    @Override
    public void afterEach(TestCaseAfterEachEvent event) {
        String error = Optional.ofNullable(event.throwable()).map(Throwable::getMessage).orElse("");
        write(testsTable, row(event.flightId(), event.timestamp(), event.testSuite(), event.testCase(),
                event.worker(), "", event.number(), event.elapsed() / 1_000_000L, error, error.isEmpty()));
    }

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneOffset.UTC);

    private static String tsText(Instant ts) {
        return TS_FMT.format(ts);
    }

    private static String row(long flightId, Instant ts, String suite, String test, String thread,
                              String label, long iteration, long elapsedMs, String error, boolean success) {
        return String.format("{\"flight_id\":%d,\"ts\":\"%s\",\"test_suite\":\"%s\",\"test_case\":\"%s\"," +
                        "\"thread\":\"%s\",\"label\":\"%s\",\"iteration\":%d,\"elapsed_ms\":%d,\"error\":\"%s\",\"success\":%b}",
                flightId, tsText(ts), jsonEscape(suite), jsonEscape(test), jsonEscape(thread), jsonEscape(label),
                iteration, elapsedMs, jsonEscape(error), success);
    }

    private static String jsonEscape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private void write(String table, String line) {
        try {
            String query = "INSERT INTO " + database + "." + table + " FORMAT JSONEachRow";
            var uri = URI.create(url + "?database=" + database + "&query=" + encode(query));
            var builder = HttpRequest.newBuilder(uri)
                    .header("Content-Type", "application/x-ndjson")
                    .POST(HttpRequest.BodyPublishers.ofString(line + "\n"));
            if (authHeader != null) builder.header("Authorization", authHeader);
            HttpResponse<String> r = HTTP.send(builder.timeout(java.time.Duration.ofSeconds(2)).build(), HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() >= 300) {
                log.warn("clickhouse write to {} failed: {} {}", table, r.statusCode(), r.body());
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            log.warn("clickhouse write to {} failed: {}", table, e.getMessage());
        }
    }

    private static String encode(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}