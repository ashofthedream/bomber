package ashes.of.bomber.builders;

import ashes.of.bomber.methods.TestCaseMethod;
import ashes.of.bomber.core.TestCase;
import com.google.common.base.Preconditions;

import java.util.function.Consumer;

public class TestCaseBuilder<T> {
    private String name;
    private boolean async;
    private ConfigurationBuilder config = new ConfigurationBuilder();
    private TestCaseMethod<T> test;

    public TestCaseBuilder<T> name(String name) {
        this.name = name;
        return this;
    }

    public TestCaseBuilder<T> async(boolean async) {
        this.async = async;
        return this;
    }

    public TestCaseBuilder<T> async() {
        return async(true);
    }

    public TestCaseBuilder<T> config(Consumer<ConfigurationBuilder> consumer) {
        consumer.accept(this.config);
        return this;
    }

    public TestCaseBuilder<T> config(ConfigurationBuilder config) {
        this.config = config;
        return this;
    }

    public TestCaseBuilder<T> test(TestCaseMethod<T> test) {
        this.test = test;
        return this;
    }

    public TestCase<T> build() {
        Preconditions.checkNotNull(name, "name is null");
        Preconditions.checkNotNull(test, "test is null");
        return new TestCase<>(name, async, test, config.build());
    }
}
