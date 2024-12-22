package ashes.of.bomber.carrier.config;

import ashes.of.bomber.Bomber;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.builders.TestGroupBuilderProvider;
import ashes.of.bomber.builders.TestSuiteBuilderProvider;
import ashes.of.bomber.carrier.config.properties.BomberProperties;
import ashes.of.bomber.carrier.scanner.TestPackageScanner;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.watcher.Watcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Constructor;

@Configuration
@EnableConfigurationProperties(BomberProperties.class)
public class BomberConfiguration {
    private static final Logger log = LogManager.getLogger();

    private final TestPackageScanner scanner;

    public BomberConfiguration(TestPackageScanner scanner) {
        this.scanner = scanner;
    }

    @Bean
    public Bomber bomberApp(BomberProperties properties) {
        log.debug("Create bomber with properties: {}", properties);

        var builder = new BomberBuilder();

        properties.sinks().forEach(name -> {
            log.debug("Found sink: {}", name);
            try {
                Class<?> cls = Class.forName(name);
                Constructor<?> constructor = cls.getConstructor();
                builder.sink((Sink) constructor.newInstance());
            } catch (Throwable e) {
                log.warn("No class found for sink: {} or some other bad thing happened, skip it", name, e);
            }
        });

        properties.watchers().forEach(name -> {
            log.debug("Found watcher: {}", name);
            try {
                Class<?> cls = Class.forName(name);
                Constructor<?> constructor = cls.getConstructor();
                builder.watcher((Watcher) constructor.newInstance());
            } catch (Throwable e) {
                log.warn("No class found for watcher: {} or some other bad thing happened, skip it", name, e);
            }
        });

        properties.tests().forEach(name -> {
            log.debug("Found test to include: {}", name);
            try {
                Class<?> cls = Class.forName(name);

                if (TestGroupBuilderProvider.class.isAssignableFrom(cls)) {
                    builder.add(TestPackageScanner.builderFromTestGroupProvider(cls));
                    return;
                }

                if (TestSuiteBuilderProvider.class.isAssignableFrom(cls)) {
                    builder.add(TestPackageScanner.builderFromTestSuiteProvider(cls));
                    return;
                }

                builder.add(cls);
            } catch (Throwable e) {
                log.warn("No class found for app: {}, skip it", name, e);
            }
        });


        var scan = properties.scan();
        if (scan != null) {
            if (!scan.packages().isEmpty()) {
                // todo here is problem, because one suite might be found in several groups
                // also group might be found via class and builder, suite too
                scanner.findTestGroups(scan.packages()).forEach(builder::add);
                scanner.findTestGroupBuilders(scan.packages()).forEach(builder::add);

//                scanner.findTestSuites(scan.packages()).forEach(builder::add);
//                scanner.findTestSuiteBuilders(scan.packages()).forEach(builder::add);
            }
        }


        return builder.build();
    }
}
