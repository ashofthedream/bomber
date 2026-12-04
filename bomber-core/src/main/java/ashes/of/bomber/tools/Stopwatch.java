package ashes.of.bomber.tools;

import ashes.of.bomber.flight.Iteration;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class Stopwatch {

    private final long timestamp = System.nanoTime();

    private final Iteration it;
    private final String label;
    private final Consumer<IterationResult> timeRecorded;

    public Stopwatch(Iteration it, String label, Consumer<IterationResult> timeRecorded) {
        this.it = it;
        this.label = label;
        this.timeRecorded = timeRecorded;
    }


    public long elapsed() {
        return System.nanoTime() - this.timestamp;
    }

    private String label() {
        return it.test().name() + (this.label.isEmpty() ? "" : "." + this.label);
    }

    public IterationResult success() {
        long elapsed = elapsed();
        String label = label();
        IterationResult record = new IterationResult(it, label, this.timestamp, elapsed, true, null);
        timeRecorded.accept(record);
        return record;
    }

    public IterationResult fail(@Nullable Throwable th) {
        long elapsed = elapsed();
        String label = label();
        IterationResult record = new IterationResult(it, label, this.timestamp, elapsed, false, th);
        timeRecorded.accept(record);
        return record;
    }

    public IterationResult fail() {
        return fail(null);
    }


    @Override
    public String toString() {
        return "Stopwatch{" + label + "}";
    }
}
