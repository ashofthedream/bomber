package ashes.of.bomber.pool;

import java.lang.invoke.MethodHandles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Executor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class WorkerThread extends Thread implements Executor {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final SynchronousQueue<Runnable> queue = new SynchronousQueue<>() ;
    private final AtomicBoolean acquired = new AtomicBoolean();

    public boolean tryAcquire() {
        return acquired.compareAndSet(false, true);
    }


    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                var task = queue.take();
                task.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return; // shutdown stop signal, not a failure
            } catch (Exception e) {
                log.warn("task failed", e);
            } finally {
                acquired.set(false);
            }
        }
    }

    @Override
    public void execute(Runnable command) {
        // a bit of busy-wait here
        // todo investigate
        for (int i = 0; i < 10000; i++) {
            boolean success = queue.offer(command);
            if (success)
                return;
        }

        throw new RuntimeException("Hey, you can't run task on %s. It's terrible situation and should be fixed".formatted(Thread.currentThread().getName()));
    }
}
