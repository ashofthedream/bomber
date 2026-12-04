package ashes.of.bomber.cli;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.Bomber;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.ConfigurationBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.builders.TestCaseBuilder;
import ashes.of.bomber.cli.config.BomberConfig;
import ashes.of.bomber.cli.config.HttpRequestConfig;
import ashes.of.bomber.cli.config.TestCaseConfig;
import ashes.of.bomber.builders.SettingsBuilder;
import ashes.of.bomber.configuration.dto.ConfigurationDto;
import ashes.of.bomber.configuration.dto.SettingsDto;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.watcher.Watcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;

@Command(name = "bomber-cli", mixinStandardHelpOptions = true, description = "Load-testing CLI runner")
public class BomberCli implements Runnable {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    @Option(names = { "-f", "--file" }, description = "Configuration file (yaml, json)")
    String file = "";

    @Option(names = { "-t", "--threads" }, description = "Threads count")
    Integer threadsCount;

    @Option(names = { "-i", "--iterations" }, description = "Iteration count")
    Long iterationsCount;

    @Option(names = { "-s", "--seconds" }, description = "Duration in seconds")
    Long seconds;

    @Parameters(index = "0..*", arity = "0..2")
    List<String> params;

    @Override
    public void run() {
        var config = createBomberConfig();
        var bomber = createBomber(config);
        bomber.start(); // blocks until the flight is over
    }

    private BomberConfig createBomberConfig() {
        try {
            if (file != null && !file.isEmpty()) {
                return createBomberConfigFromFile();
            }
            return createBomberConfigFromOptions();
        } catch (CommandLine.ParameterException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage() == null ? "invalid configuration" : e.getMessage(), e);
        }
    }

    private BomberConfig createBomberConfigFromFile() {
        log.info("Config file provided");
        try {
            var f = new File(file);
            var mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(f, BomberConfig.class);
        } catch (IOException e) {
            throw new CommandLine.ParameterException(new CommandLine(this), "Can't read config from file: " + file, e);
        }
    }

    private BomberConfig createBomberConfigFromOptions() {
        var sinks = List.of(
                "ashes.of.bomber.sink.histogram.HistogramTimelineSink",
                "ashes.of.bomber.sink.histogram.HistogramSink"
        );

        var watchers = List.of();
        var settings = new SettingsDto()
                .setTime(seconds)
                .setThreads(threadsCount)
                .setIterations(iterationsCount);

        var configuration = new ConfigurationDto()
                .setSettings(settings);

        if (params == null || params.size() < 2)
            throw new CommandLine.ParameterException(new CommandLine(this), "please profile method, like GET or POST and URL");

        var http = new HttpRequestConfig(params.get(0), params.get(1), null);
        var testCases = List.of(
                new TestCaseConfig("params", false, null, http)
        );

        return new BomberConfig(sinks, List.of(), configuration, testCases);
    }

    private Bomber createBomber(BomberConfig config) {
        var app = new TestGroupBuilder()
                .name("cli")
                .createSuite(suite -> {
                    suite.name("cli");

                    if (config.configuration() != null) {
                        suite.config(buildConfiguration(config.configuration()));
                    }

                    config.testCases().forEach(testCaseCfg -> {
                            suite.testCase(builder -> buildTestCase(builder, testCaseCfg));
                    });
                });

        var builder = new BomberBuilder()
                .add(app);

        if (config.sinks() != null) {
            config.sinks().forEach(name -> {
                log.debug("Found sink: {}", name);
                try {
                    Class<?> cls = Class.forName(name);
                    Constructor<?> constructor = cls.getConstructor();
                    builder.sink((Sink) constructor.newInstance());
                } catch (Throwable e) {
                    log.warn("No class found for sink: {} or some other bad thing happened, skip it", name, e);
                }
            });
        }

        if (config.watchers() != null) {
            config.watchers().forEach(name -> {
                log.debug("Found watcher: {}", name);
                try {
                    Class<?> cls = Class.forName(name);
                    Constructor<?> constructor = cls.getConstructor();
                    builder.watcher((Watcher) constructor.newInstance());
                } catch (Throwable e) {
                    log.warn("No class found for watcher: {} or some other bad thing happened, skip it", name, e);
                }
            });
        }

        return builder
                .build();
    }

    private ConfigurationBuilder buildConfiguration(ConfigurationDto cfg) {
        var b = new ConfigurationBuilder();

        if (cfg.getSettings() != null)
            b.settings(buildSettings(cfg.getSettings()));

        return b;
    }

    private SettingsBuilder buildSettings(SettingsDto cfg) {
        var b = new SettingsBuilder();
        if (cfg.getThreads() != null)
            b.setThreads(cfg.getThreads());

        if (cfg.getTime() != null)
            b.setSeconds(cfg.getTime());

        if (cfg.getIterations() != null)
            b.setIterations(cfg.getIterations());

        return b;
    }

    private void buildTestCase(TestCaseBuilder<?> testCase, TestCaseConfig config) {
        testCase.name(config.name())
                .async(config.async());

        if (config.configuration() != null) {
            testCase.config(buildConfiguration(config.configuration()));
        }

        var http = config.http();
        if (http != null) {
            testCase.test((context, tools) -> {
                var client = HttpClient.newHttpClient();
                var request = HttpRequest.newBuilder(URI.create(http.url()))
                        .method(http.method().toUpperCase(), BodyPublishers.noBody())
                        .build();
                var stopwatch = tools.stopwatch("async");

                if (config.async()) {
                    client.sendAsync(request, BodyHandlers.discarding())
                            .whenComplete((resp, err) -> {
                                if (err == null) stopwatch.success();
                                else stopwatch.fail();
                            });
                } else {
                    try {
                        client.send(request, BodyHandlers.discarding());
                        stopwatch.success();
                    } catch (Exception e) {
                        stopwatch.fail();
                    }
                }
            });
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new BomberCli()).execute(args);
        System.exit(exitCode);
    }
}