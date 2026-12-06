package ashes.of.bomber.functions;

import java.util.function.Supplier;

public class MemoizingSupplier<T> implements Supplier<T> {

    private volatile boolean init;
    private volatile T value;
    private final Supplier<T> supplier;

    public MemoizingSupplier(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    @Override
    public T get() {
        if (!this.init) {
            synchronized(this) {
                if (!this.init) {
                    value = supplier.get();
                    init = true;
                }
            }
        }

        return value;
    }
}
