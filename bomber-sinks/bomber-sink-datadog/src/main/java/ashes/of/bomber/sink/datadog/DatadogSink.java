package ashes.of.bomber.sink.datadog;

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
import java.util.Optional;

/**
 * Best-effort sink: pushes timer values to Datadog v2 /api/v2/series over plain HTTP (stdlib, no datadog client dep).
 * shortcut: no batching, one POST per record; upgrade to batched points or the dogstatsd agent line when volume grows.
 */
public class DatadogSink implements Sink {

    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final String url;
    private final String apiKey;

    public DatadogSink(String url, String apiKey) {
        this.url = url;
        this.apiKey = apiKey;
    }

    public DatadogSink(String apiKey) {
        this("https://api.datadoghq.com", apiKey);
    }

    @Override
    public void timeRecorded(IterationResult record) {
        Iteration it = record.iteration();
        String error = Optional.ofNullable(record.error()).map(Throwable::getMessage).orElse("");
        series("bomber_stopwatch_records", it.test().testSuite(), it.test().testCase(), it.thread(), record.label(), error, record.elapsed());
    }

    @Override
    public void afterEach(TestCaseAfterEachEvent event) {
        String error = Optional.ofNullable(event.throwable()).map(Throwable::getMessage).orElse("");
        series("bomber_tests", event.testSuite(), event.testCase(), event.worker(), "", error, event.elapsed());
    }

    private void series(String metric, String suite, String test, String thread, String label, String error, long elapsedMs) {
        try {
            String body = "{\"series\":[{\"metric\":\"" + metric + "\",\"tags\":[\"testSuite:" + tag(suite)
                    + "\",\"testCase:" + tag(test) + "\",\"thread:" + tag(thread) + "\",\"label:" + tag(label)
                    + "\",\"error:" + tag(error) + "\"],\"points\":[{\"timestamp\":" + System.currentTimeMillis() / 1000 + ",\"value\":" + elapsedMs + "}]}]}";
            var request = HttpRequest.newBuilder(URI.create(url + "/api/v2/series"))
                    .header("Content-Type", "application/json")
                    .header("DD-API-KEY", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> r = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() >= 300) {
                log.warn("datadog write failed: {} {}", r.statusCode(), r.body());
            }
        } catch (IOException | InterruptedException e) {
            log.warn("datadog write failed: {}", e.getMessage());
        }
    }

    private static String tag(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
