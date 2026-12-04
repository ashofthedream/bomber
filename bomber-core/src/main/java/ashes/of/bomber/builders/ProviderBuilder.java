package ashes.of.bomber.builders;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class ProviderBuilder {

    public record Context(Map<Class<?>, Supplier<?>> scope, Class<?>[] types, Object[] args) {
        public Supplier<?> getByType(Class<?> cls) {
            return scope.get(cls);
        }
    }

    private final List<ProviderBuilder> other = new ArrayList<>();
    private final Map<Class<?>, Supplier<?>> scope = new LinkedHashMap<>();

    public ProviderBuilder addAll(ProviderBuilder builder) {
        other.add(builder);
        return this;
    }

    public ProviderBuilder add(Class<?> cls, Supplier<?> supplier) {
        scope.put(cls, supplier);
        return this;
    }

    public Context build() {
        other.forEach(provider -> {
            var ctx = provider.build();
            ctx.scope().forEach(scope::putIfAbsent);
        });

        var types = new Class[scope.size()];
        var args = new Object[scope.size()];

        var seq = new AtomicInteger();
        scope.forEach((type, supplier) -> {
            int i = seq.getAndIncrement();
            types[i] = type;
            args[i] = supplier.get();
        });

        return new Context(scope, types, args);
    }
}
