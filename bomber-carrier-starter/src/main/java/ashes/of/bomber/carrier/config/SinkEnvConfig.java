package ashes.of.bomber.carrier.config;

import ashes.of.bomber.sink.clickhouse.ClickHouseSink;
import ashes.of.bomber.sink.influx.InfluxDbSink;
import ashes.of.bomber.sink.prometheus.PrometheusSink;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Sinks are NOT in the bomber.sinks class-name list of application.yml; instead they are
 * plain Spring beans so every carrier app on the classpath picks them up here, once.
 * Values come from compose env (BOMBER_*); fall back to compose service names so the
 * stock docker-compose works without per-app env, and to localhost defaults for host runs.
 */
@Configuration
public class SinkEnvConfig {
    private static final Logger log = LogManager.getLogger(SinkEnvConfig.class);

    private String env(String name, String fallback) {
        String v = System.getenv(name);
        return v == null || v.isEmpty() ? fallback : v;
    }

    @Bean
    public InfluxDbSink influxSink() {
        String url = env("BOMBER_INFLUX_URL", "http://bomber-influxdb:8086");
        String org = env("BOMBER_INFLUX_ORG", "bomber");
        String bucket = env("BOMBER_INFLUX_BUCKET", "bomber");
        String token = env("BOMBER_INFLUX_TOKEN", "dev-token");
        log.info("carrier sink influx: {} org={} bucket={}", url, org, bucket);
        return new InfluxDbSink(url, org, bucket, token);
    }

    @Bean
    public ClickHouseSink clickHouseSink() {
        String url = env("BOMBER_CLICKHOUSE_URL", "http://bomber-clickhouse:8123");
        String db = env("BOMBER_CLICKHOUSE_DB", "bomber");
        String user = env("BOMBER_CLICKHOUSE_USER", "default");
        String password = env("BOMBER_CLICKHOUSE_PASSWORD", "dev-clickhouse");
        log.info("carrier sink clickhouse: {} db={} user={}", url, db, user);
        return new ClickHouseSink(url, db, "bomber_calls", "bomber_tests", user, password);
    }

    @Bean
    public PrometheusSink prometheusSink() {
        String url = env("BOMBER_PROMETHEUS_URL", "http://pushgateway:9091");
        log.info("carrier sink prometheus pushgateway: {}", url);
        return new PrometheusSink(url, "bomber", System.getenv().getOrDefault("HOSTNAME", "carrier"));
    }
}