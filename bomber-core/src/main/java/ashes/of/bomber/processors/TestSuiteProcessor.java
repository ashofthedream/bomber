package ashes.of.bomber.processors;

import ashes.of.bomber.annotations.AfterEach;
import ashes.of.bomber.annotations.AfterTestCase;
import ashes.of.bomber.annotations.AfterTestSuite;
import ashes.of.bomber.annotations.BeforeEach;
import ashes.of.bomber.annotations.BeforeTestCase;
import ashes.of.bomber.annotations.BeforeTestSuite;
import ashes.of.bomber.annotations.LoadTestCase;
import ashes.of.bomber.annotations.LoadTestSuite;
import ashes.of.bomber.builders.TestSuiteBuilder;
import com.google.common.base.Strings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.function.Supplier;


public class TestSuiteProcessor<T> {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final TestSuiteBuilder<T> builder;

    public TestSuiteProcessor(TestSuiteBuilder<T> builder) {
        this.builder = builder;
    }

    public TestSuiteBuilder<T> process(Class<T> cls, Supplier<T> supplier) {
        log.debug("Start process test suite: {}", cls);
        builder.config(config -> config.process(cls));

        var suite = cls.getAnnotation(LoadTestSuite.class);
        if (suite != null) {
            builder.name(!Strings.isNullOrEmpty(suite.name()) ? suite.name() : cls.getSimpleName());

            if (suite.shared()) {
                builder.withSharedContext(supplier);
            } else {
                builder.withPrivateContext(supplier);
            }

        } else {
            // todo may be user should always annotate class with @LoadTestSuite
            builder.name(cls.getSimpleName());
        }


        for (var method : cls.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (Modifier.isStatic(modifiers) || !Modifier.isPublic(modifiers))
                continue;

            log.trace("process suite: {} method: {}", cls, method.getName());
            try {
                var beforeSuite = method.getAnnotation(BeforeTestSuite.class);
                if (beforeSuite != null)
                    buildBeforeSuite(method, beforeSuite);

                var beforeCase = method.getAnnotation(BeforeTestCase.class);
                if (beforeCase != null)
                    buildBeforeCase(method, beforeCase);

                var beforeEach = method.getAnnotation(BeforeEach.class);
                if (beforeEach != null)
                    buildBeforeEach(method, beforeEach);

                var testCase = method.getAnnotation(LoadTestCase.class);
                if (testCase != null)
                    buildTestCase(method, testCase);

                var afterEach = method.getAnnotation(AfterEach.class);
                if (afterEach != null)
                    buildAfterEach(method, afterEach);

                var afterCase = method.getAnnotation(AfterTestCase.class);
                if (afterCase != null)
                    buildAfterCase(method, afterCase);

                var afterSuite = method.getAnnotation(AfterTestSuite.class);
                if (afterSuite != null)
                    buildAfterSuite(method, afterSuite);

            } catch (Exception e) {
                log.warn("Can't process test suite class: {} method: {}", cls.getName(), method.getName(), e);
//                throw new RuntimeException(e);
            }
        }

//        boolean consf = false;
//        for (var constructor : cls.getConstructors()) {
//            int modifiers = constructor.getModifiers();
//            if (!Modifier.isPublic(modifiers))
//                continue;
//
//            Parameter[] p = constructor.getParameters();
//            if (p.length > 0) {
//                throw new RuntimeException("ANUS");
//            }
//        }
//
//
//        if (consf) {
//            throw new RuntimeException("No constructor found");
//        }

        return builder;
    }

    private void buildTestCase(Method method, LoadTestCase testCase) {
        if (testCase.disabled()) {
            log.debug("Test case: {} is disabled", method.getName());
            return;
        }

        builder.testCase(builder -> {
            new TestCaseProcessor<>(builder)
                    .process(method, testCase);
        });
    }

    private void buildBeforeSuite(Method method, BeforeTestSuite beforeAll) throws Exception {
        log.debug("Found @BeforeTestSuite method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.beforeSuite(beforeAll.onlyOnce(), instance -> mh.bindTo(instance).invoke());
    }

    private void buildBeforeCase(Method method, BeforeTestCase beforeAll) throws Exception {
        log.debug("Found @BeforeTestCase method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.beforeCase(beforeAll.onlyOnce(), instance -> mh.bindTo(instance).invoke());
    }
    
    private void buildBeforeEach(Method method, BeforeEach beforeEach) throws Exception {
        log.debug("Found @BeforeEachIteration method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.beforeEach(instance -> mh.bindTo(instance).invoke());
    }

    private void buildAfterEach(Method method, AfterEach afterEach) throws Exception {
        log.debug("Found @AfterEachIteration method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.afterEach(instance -> mh.bindTo(instance).invoke());
    }

    private void buildAfterCase(Method method, AfterTestCase afterAll) throws Exception {
        log.debug("Found @AfterTestCase method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.afterCase(afterAll.onlyOnce(), instance -> mh.bindTo(instance).invoke());
    }

    private void buildAfterSuite(Method method, AfterTestSuite afterAll) throws Exception {
        log.debug("Found @AfterTestSuite method: {}", method.getName());
        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        builder.afterSuite(afterAll.onlyOnce(), instance -> mh.bindTo(instance).invoke());
    }
}
