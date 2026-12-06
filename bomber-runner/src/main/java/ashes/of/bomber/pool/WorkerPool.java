package ashes.of.bomber.pool;

import java.lang.invoke.MethodHandles;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;


public class WorkerPool implements ExecutorService {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    private final AtomicInteger threadNumberSeq = new AtomicInteger();
    private final List<WorkerThread> workers = new CopyOnWriteArrayList<>();

    public WorkerPool(int count) {
        for (int i = 0; i < count; i++)
            createWorker();
    }

    private static void uncaughtExceptionHandler(Thread t, Throwable e) {
        if (e instanceof ThreadDeath)
            return;
        log.error("Uncaught exception in thread: {}", t.getName(), e);
    }


    private void createWorker() {
        var thread = new WorkerThread();
        thread.setName(String.format("bomber-worker-%04d", threadNumberSeq.incrementAndGet()));
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(WorkerPool::uncaughtExceptionHandler);
        thread.start();

        log.debug("Created new worker: {}", thread.getName());
        workers.add(thread);
    }

    @Override
    public void shutdown() {
        log.info("Shutdown WorkerPool, {} workers will receive a stop signal", workers.size());

        workers.forEach(WorkerPool::interruptQuietly);
        workers.clear();
    }

    private static void interruptQuietly(Thread thread) {
        thread.interrupt();
        try {
            thread.join(250);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public List<Runnable> shutdownNow() {
        return List.of();
    }

    @Override
    public boolean isShutdown() {
        return false;
    }

    @Override
    public boolean isTerminated() {
        return false;
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return false;
    }

    @Override
    public <T> Future<T> submit(Callable<T> task) {
        return null;
    }

    @Override
    public <T> Future<T> submit(Runnable task, T result) {
        return null;
    }

    @Override
    public Future<?> submit(Runnable task) {
        return null;
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) throws InterruptedException {
        return List.of();
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException {
        return List.of();
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks) throws InterruptedException, ExecutionException {
        return null;
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        return null;
    }

    @Override
    public void execute(Runnable command) {
        for (var worker : workers) {
            if (worker.tryAcquire()) {
                worker.execute(command);
                return;
            }
        }
    }
}
