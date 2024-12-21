package ashes.of.bomber.carrier.config;

import ashes.of.bomber.Bomber;
import ashes.of.bomber.builders.BomberBuilder;
import ashes.of.bomber.builders.TestGroupBuilder;
import ashes.of.bomber.builders.TestGroupBuilderProvider;
import ashes.of.bomber.builders.TestSuiteBuilderProvider;
import ashes.of.bomber.carrier.config.properties.BomberProperties;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.watcher.Watcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Constructor;
import java.util.function.Supplier;

@Configuration
//@ConditionalOnProperty("bomber")
@EnableConfigurationProperties(BomberProperties.class)
public class BomberConfiguration {
    private static final Logger log = LogManager.getLogger();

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
                    var provider = (TestGroupBuilderProvider) cls.getConstructor().newInstance();
                    builder.add(provider.provide());
                    return;
                }

                if (TestSuiteBuilderProvider.class.isAssignableFrom(cls)) {
                    var provider = (TestSuiteBuilderProvider<?>) cls.getConstructor().newInstance();
                    builder.add(new TestGroupBuilder()
                            .addSuite(provider.provide())
                    );
                    return;
                }

                builder.add(cls);
            } catch (Throwable e) {
                log.warn("No class found for app: {}, skip it", name, e);
            }
        });

        return builder.build();
    }
}
