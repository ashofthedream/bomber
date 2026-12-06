package ashes.of.bomber.methods;

import java.lang.invoke.MethodHandles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.atomic.AtomicBoolean;

public class LifeCycleHolder<T> implements LifeCycleMethod<T> {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final boolean onlyOnce;
    private final AtomicBoolean check = new AtomicBoolean();
    private final LifeCycleMethod<T> method;

    public LifeCycleHolder(boolean onlyOnce, LifeCycleMethod<T> method) {
        this.onlyOnce = onlyOnce;
        this.method = method;
    }

    @Override
    public void call(T context) throws Throwable {
        if (!onlyOnce) {
            method.call(context);
            return;
        }

        // first thread initializes the content, all other - wait for initialization
        synchronized (check) {
            if (check.compareAndSet(false, true))
                method.call(context);
        }
    }

    public void reset() {
        check.set(false);
    }
}
