package ashes.of.bomber.processors;

import ashes.of.bomber.annotations.LoadTestGroup;
import ashes.of.bomber.annotations.LoadTestSuite;
import ashes.of.bomber.annotations.Provide;
import ashes.of.bomber.builders.TestGroupBuilder;
import com.google.common.base.Strings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicReference;


public class TestGroupProcessor {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final TestGroupBuilder builder = new TestGroupBuilder();
    private final AtomicReference<Object> group = new AtomicReference<>();

    public TestGroupBuilder process(Class<?> cls) {
        log.debug("Start process app: {} ", cls);
        builder.config(config -> config.process(cls));

        for (Method method : cls.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (Modifier.isStatic(modifiers) || !Modifier.isPublic(modifiers))
                continue;

            log.debug("Process app: {}, method: {}", cls, method.getName());
            try {
                var provide = method.getAnnotation(Provide.class);
                if (provide != null)
                    provide(cls, method, provide);

            } catch (Exception e) {
                log.warn("Can't process method: {}", method.getName(), e);
            }
        }

        var group = cls.getAnnotation(LoadTestGroup.class);
        var suite = cls.getAnnotation(LoadTestSuite.class);
        if (group == null && suite == null)
            throw new RuntimeException("Class should be market with @LoadTestGroup or @LoadTestSuite");

        if (group != null && group.testSuites().length < 1 && suite == null) {
            throw new RuntimeException("Class should contains at least one test suite @LoadTestGroup(testSuites = {ExampleTestSuite.class}) or should be marked by @LoadTestSuite");
        }

        if (group != null) {
            builder.name(!Strings.isNullOrEmpty(group.name()) ? group.name() : cls.getSimpleName());
            for (var testSuiteClass : group.testSuites()) {
                log.debug("Add testSuiteClass: {}", testSuiteClass);
                builder.testSuiteClass(testSuiteClass);
            }
        } else {
            builder.name(!Strings.isNullOrEmpty(suite.name()) ? suite.name() : cls.getSimpleName());
        }

        if (suite != null) {
            builder.testSuiteClass(cls);
        }

        return builder;
    }

    private void provide(Class<?> cls, Method method, Provide provide) throws IllegalAccessException {
        Class<?> ret = method.getReturnType();

        MethodHandle mh = MethodHandles.lookup().unreflect(method);
        AtomicReference<Object> object = new AtomicReference<>();

        builder.provide(ret, () -> {
            Object res = object.get();
            if (res == null) {
                log.debug("init provider type: {}", ret);
                try {
                    Object group = getOrCreateGroup(cls);

                    Object result = mh.bindTo(group).invoke();
                    object.set(result);

                    return result;
                } catch (Throwable e) {
                    log.warn("Can't create binding: {}", ret);
                    throw new RuntimeException(e);
                }
            }

            return res;
        });
    }

    private Object getOrCreateGroup(Class<?> cls) throws Throwable {
        var a = group.get();
        if (a == null) {
            log.debug("init provider app: {}", cls);

            Object created = cls.getConstructor().newInstance();
            group.set(created);
            return created;
        }

        return a;
    }
}
