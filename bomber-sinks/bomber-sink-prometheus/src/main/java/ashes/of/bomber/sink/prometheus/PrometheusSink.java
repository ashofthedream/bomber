package ashes.of.bomber.sink.prometheus;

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
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Best-effort sink: pushes metrics as text exposition format to the Prometheus Pushgateway (stdlib, no prometheus client dep).
 * Works with short-lived test apps (pull-based scraping does not fit them). Keeps an in-memory counter per label set and pushes its absolute value, so Prometheus sees a monotonic counter.
 * shortcut: no histogram buckets (elapsed is a gauge per record), no in-process registry/endpoint (apps are short-lived); upgrade to io.prometheus:prometheus-metrics 1.x + a real registry and scrape endpoint on the long-running atc-app when flights should be scraped live.
 */
public class PrometheusSink implements Sink {

    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private final String url;
    private final String job;
    private final String instance;
    private final Map<String, AtomicLong> counters = new ConcurrentHashMap<>();

    public PrometheusSink(String url, String job, String instance) {
        this.url = url;
        this.job = job;
        this.instance = instance;
    }

    public PrometheusSink() {
        this("http://localhost:9091", "bomber", hostName());
    }

    @Override
    public void timeRecorded(IterationResult record) {
        Iteration it = record.iteration();
        String error = Optional.ofNullable(record.error()).map(Throwable::getMessage).orElse("");
        String labels = labels("test_suite", it.test().testSuite(), "test_case", it.test().testCase(),
                "thread", it.thread(), "label", record.label(), "error", error);
        push("bomber_calls_total", labels, inc(labels), "counter", "Total bomber call records.");
        push("bomber_call_elapsed_ms", labels, record.elapsed(), "gauge", "Elapsed ms of a bomber call record.");
    }

    @Override
    public void afterEach(TestCaseAfterEachEvent event) {
        String error = Optional.ofNullable(event.throwable()).map(Throwable::getMessage).orElse("");
        String labels = labels("test_suite", event.testSuite(), "test_case", event.testCase(),
                "thread", event.worker(), "error", error);
        push("bomber_tests_total", labels, inc(labels), "counter", "Total bomber test results.");
        push("bomber_test_elapsed_ms", labels, event.elapsed(), "gauge", "Elapsed ms of a bomber test case.");
    }

    private long inc(String labels) {
        return counters.computeIfAbsent(labels, k -> new AtomicLong()).incrementAndGet();
    }

    private void push(String metric, String labels, long value, String type, String help) {
        try {
            String body = "# HELP " + metric + " " + help + "\n"
                    + "# TYPE " + metric + " " + type + "\n"
                    + metric + "{" + labels + "} " + value + "\n";
            var uri = URI.create(url + "/metrics/job/" + enc(job) + "/instance/" + enc(instance));
            var request = HttpRequest.newBuilder(uri)
                    .header("Content-Type", "text/plain; version=0.0.4")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> r = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() >= 300) {
                log.warn("pushgateway push of {} failed: {} {}", metric, r.statusCode(), r.body());
            }
        } catch (IOException | InterruptedException e) {
            log.warn("pushgateway push of {} failed: {}", metric, e.getMessage());
        }
    }

    private static String labels(String... kv) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kv.length; i += 2) {
            if (sb.length() > 0) sb.append(",");
            sb.append(kv[i]).append("=\"").append(pv(kv[i + 1])).append("\"");
        }
        return sb.toString();
    }

    private static String pv(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\n", "\\n").replace("\"", "\\\"");
    }

    private static String enc(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static String hostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (java.net.UnknownHostException e) {
            return "unknown";
        }
    }
}