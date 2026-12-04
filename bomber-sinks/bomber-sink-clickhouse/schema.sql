-- DDL for bomber-sink-clickhouse. Applied once by clickhouse/clickhouse-server
-- /docker-entrypoint-initdb.d on first start; run by hand on an existing stand:
--   clickhouse-client --file bomber-sinks/bomber-sink-clickhouse/schema.sql
-- Column names MUST stay in sync with row() in ClickHouseSink.java (a missing
-- column is an insert error -> row lost with only a warn in the log).

CREATE DATABASE IF NOT EXISTS bomber;

CREATE TABLE IF NOT EXISTS bomber.bomber_calls (
    flight_id   UInt64,
    ts          DateTime64(3, 'UTC'),
    carrier_id  LowCardinality(String) DEFAULT '',
    test_suite  LowCardinality(String),
    test_case   LowCardinality(String),
    thread      LowCardinality(String),
    label       LowCardinality(String),
    iteration   UInt64,
    elapsed_ms  UInt64,
    success     UInt8 DEFAULT 1,
    error_type  LowCardinality(String) DEFAULT '',
    error       String DEFAULT ''
) ENGINE = MergeTree
PARTITION BY toYYYYMM(ts)
ORDER BY (flight_id, test_suite, test_case, ts);

CREATE TABLE IF NOT EXISTS bomber.bomber_tests (
    flight_id   UInt64,
    ts          DateTime64(3, 'UTC'),
    carrier_id  LowCardinality(String) DEFAULT '',
    test_suite  LowCardinality(String),
    test_case   LowCardinality(String),
    thread      LowCardinality(String),
    label       LowCardinality(String) DEFAULT '',
    iteration   UInt64,
    elapsed_ms  UInt64,
    success     UInt8 DEFAULT 1,
    error_type  LowCardinality(String) DEFAULT '',
    error       String DEFAULT ''
) ENGINE = MergeTree
PARTITION BY toYYYYMM(ts)
ORDER BY (flight_id, test_suite, test_case, ts);