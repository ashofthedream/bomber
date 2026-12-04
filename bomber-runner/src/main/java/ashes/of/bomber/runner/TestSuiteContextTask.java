package ashes.of.bomber.runner;

import java.lang.invoke.MethodHandles;
import ashes.of.bomber.core.TestSuite;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.concurrent.CountDownLatch;

public class TestSuiteContextTask {
    private static final Logger log = LogManager.getLogger(MethodHandles.lookup().lookupClass());

    @Nullable
    private volatile Object context;

    public void runBeforeSuite(TestSuite<Object> testSuite, CountDownLatch latch) {
        if (this.context != null)
            log.error("Worker has context, this is looks like bug");

        this.context = testSuite.getContext();
        testSuite.beforeSuite(context);
        latch.countDown();
    }

    public void runAfterSuite(TestSuite<Object> testSuite, CountDownLatch latch) {
        testSuite.afterSuite(context);
        this.context = null;
        latch.countDown();
    }

    @Nullable
    public Object getContext() {
        return context;
    }
}
