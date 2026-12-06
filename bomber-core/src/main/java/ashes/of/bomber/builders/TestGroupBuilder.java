package ashes.of.bomber.builders;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.core.TestGroup;
import ashes.of.bomber.core.TestSuite;
import ashes.of.bomber.processors.TestGroupProcessor;
import ashes.of.bomber.processors.TestSuiteProcessor;
import ashes.of.bomber.functions.TriConsumer;
import com.google.common.base.Preconditions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class TestGroupBuilder {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private String name;

    private ProviderBuilder provider = new ProviderBuilder();
    private ConfigurationBuilder configuration = new ConfigurationBuilder();

    /**
     * Test suites for run
     */
    private final List<TestSuiteBuilder<?>> testSuites = new ArrayList<>();

    public static TestGroupBuilder create(Class<?> cls) {
        Objects.requireNonNull(cls, "cls is null");
        return new TestGroupProcessor()
                .process(cls);
    }

    public TestGroupBuilder name(String name) {
        Objects.requireNonNull(name, "name is null");
        this.name = name;
        return this;
    }

    public TestGroupBuilder config(Consumer<ConfigurationBuilder> consumer) {
        consumer.accept(configuration);
        return this;
    }

    public TestGroupBuilder config(ConfigurationBuilder config) {
        this.configuration = config;
        return this;
    }


    public TestGroupBuilder provide(Class<?> cls, Supplier<?> supplier) {
        provider.add(cls, supplier);
        return this;
    }

    public TestGroupBuilder provide(Consumer<ProviderBuilder> builder) {
        builder.accept(provider);
        return this;
    }


    private <T> TestSuiteBuilder<T> newSuiteBuilder() {
        return new TestSuiteBuilder<T>()
                .config(new ConfigurationBuilder(configuration));
    }

    public <T> TestGroupBuilder createSuite(Consumer<TestSuiteBuilder<T>> consumer) {
        TriConsumer<TestSuiteBuilder<T>, Void, Void> c = (builder, a1, a2) -> consumer.accept(builder);
        return createSuite(c, null, null);
    }

    public <T, A> TestGroupBuilder createSuite(BiConsumer<TestSuiteBuilder<T>, A> consumer, A arg1) {
        TriConsumer<TestSuiteBuilder<T>, A, Void> c = (builder, a1, v) -> consumer.accept(builder, a1);
        return createSuite(c, arg1, null);
    }

    public <T, A, B> TestGroupBuilder createSuite(TriConsumer<TestSuiteBuilder<T>, A, B> consumer, A arg1, B arg2) {
        TestSuiteBuilder<T> builder = newSuiteBuilder();
        consumer.accept(builder, arg1, arg2);

        return addSuite(builder);
    }

    public <T> TestGroupBuilder addSuite(TestSuiteBuilder<T> builder) {
        testSuites.add(builder);
        return this;
    }


    public <T> TestGroupBuilder testSuiteObject(T testSuite) {
        return testSuite((Class<T>) testSuite.getClass(), () -> testSuite);
    }

    public <T> TestGroupBuilder testSuiteClass(Class<T> cls) {
        return testSuiteClass(cls, b -> b.addAll(provider));
    }

    public <T> TestGroupBuilder testSuiteClass(Class<T> cls, Consumer<ProviderBuilder> consumer) {
        ProviderBuilder b = new ProviderBuilder()
                .addAll(provider);

        consumer.accept(b);

        return testSuite(cls, () -> {
            try {
                log.warn("create test suite instance: {}", cls);
                ProviderBuilder.Context context = b.build();
                Constructor<?> selected = null;

                for (Constructor<?> constructor : cls.getConstructors()) {
                    if (!isCompatibleConstructor(constructor, context))
                        continue;

                    if (selected != null)
                        log.warn("found at least one matching constructor: {}, already found: {}, check it", constructor, selected);

                    selected = constructor;
                }

                if (selected == null)
                    throw new Exception("constructor not found");

                Object testSuite = selected
                        .newInstance(context.args());

                return cls.cast(testSuite);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create new instance of test suite", e);
            }
        });
    }

    private boolean isCompatibleConstructor(Constructor<?> constructor, ProviderBuilder.Context context) {
        int modifiers = constructor.getModifiers();
        if (!Modifier.isPublic(modifiers)) {
            log.debug("private constructor: {}, skip", constructor);
            return false;
        }

        var params = constructor.getParameterTypes();
        log.debug("check constructor: {}, params: {}", constructor, params);
        for (var param : params) {
            Supplier<?> arg = context.getByType(param);
            if (arg == null) {
                log.debug("argument for param: {} not found, skip", param);
                return false;
            }
        }

        return true;
    }

    public <T> TestGroupBuilder testSuiteClass(Class<T> cls, Object... args) {
        Class<?>[] types = Stream.of(args)
                .map(Object::getClass)
                .toArray(Class[]::new);

        return testSuiteClass(cls, types, args);
    }

    public <T> TestGroupBuilder testSuiteClass(Class<T> cls, Class<?>[] types, Object... args) {
        return testSuite(cls, () -> {
            try {
                return cls.getConstructor(types).newInstance(args);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create new instance of test suite", e);
            }
        });
    }

    private <T> TestGroupBuilder testSuite(Class<T> cls, Supplier<T> supplier) {
        TestSuiteBuilder<T> b = new TestSuiteProcessor<T>(newSuiteBuilder())
                .process(cls, supplier);

        return addSuite(b);
    }

    public TestGroup build() {
        Preconditions.checkNotNull(name, "name is null");
        Preconditions.checkArgument(!testSuites.isEmpty(), "No test suites found");

        List<TestSuite<?>> suites = testSuites.stream()
                .map(TestSuiteBuilder::build)
                .collect(Collectors.toList());

        return new TestGroup(name, suites);
    }
}
