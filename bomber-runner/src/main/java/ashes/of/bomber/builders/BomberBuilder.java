package ashes.of.bomber.builders;

import ashes.of.bomber.Bomber;
import ashes.of.bomber.sink.Sink;
import ashes.of.bomber.watcher.Watcher;
import com.google.common.base.Preconditions;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BomberBuilder {

    private final List<Sink> sinks = new CopyOnWriteArrayList<>();
    private final List<Watcher> watchers = new CopyOnWriteArrayList<>();
    private final List<TestGroupBuilder> groups = new CopyOnWriteArrayList<>();

    private ProviderBuilder provider = new ProviderBuilder();

    public BomberBuilder sink(Sink sink) {
        this.sinks.add(sink);
        return this;
    }

    public BomberBuilder sinks(List<Sink> sinks) {
        this.sinks.addAll(sinks);
        return this;
    }

    public BomberBuilder watcher(Watcher watcher) {
        this.watchers.add(watcher);
        return this;
    }

    public BomberBuilder add(Class<?> app) {
        return add(TestGroupBuilder.create(app));
    }

    public BomberBuilder add(TestGroupBuilder group) {
        // todo check group with same name
        this.groups.add(group);
        return this;
    }

    public BomberBuilder provider(ProviderBuilder provider) {
        this.provider = provider;
        return this;
    }

    public Bomber build() {
        Preconditions.checkArgument(!groups.isEmpty(), "No groups found");

        var g = groups.stream()
                .peek(b -> b.provide(pr -> pr.addAll(provider)))
                .map(TestGroupBuilder::build)
                .toList();

        return new Bomber(sinks, watchers, g);
    }
}
