package edu.aust.rbfotp.core;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-pool wrapper used by the FOTP execution block.
 */
public class ThreadPoolManager implements AutoCloseable {
    private final ThreadPoolExecutor executor;
    private final STCalculator stCalculator;
    private final ThroughputDetector throughputDetector;
    private final Counter counter;
    private final ResponseSender responseSender;

    public ThreadPoolManager(int initialPoolSize,
                             int maxPoolSize,
                             int queueCapacity,
                             STCalculator stCalculator,
                             ThroughputDetector throughputDetector,
                             Counter counter,
                             ResponseSender responseSender) {
        this.stCalculator = Objects.requireNonNull(stCalculator);
        this.throughputDetector = Objects.requireNonNull(throughputDetector);
        this.counter = Objects.requireNonNull(counter);
        this.responseSender = Objects.requireNonNull(responseSender);
        BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(queueCapacity);
        this.executor = new ThreadPoolExecutor(
                initialPoolSize,
                maxPoolSize,
                30L,
                TimeUnit.SECONDS,
                queue,
                new NamedThreadFactory("rbfotp-worker"),
                new ThreadPoolExecutor.AbortPolicy()
        );
        this.executor.prestartAllCoreThreads();
    }

    public boolean submit(Request request) {
        try {
            executor.execute(() -> executeRequest(request));
            return true;
        } catch (RuntimeException ex) {
            request.setStatus(RequestStatus.REJECTED);
            counter.incrementRejected();
            responseSender.send(new Response(request.getId(), RequestStatus.REJECTED, "Thread pool rejected request", 0));
            return false;
        }
    }

    private void executeRequest(Request request) {
        request.setStatus(RequestStatus.RUNNING);
        request.setExecutionStartNanoTime(System.nanoTime());
        try {
            Thread.sleep(Math.max(1, request.getEstimatedServiceTimeMs()));
            request.setStatus(RequestStatus.COMPLETED);
            request.setExecutionEndNanoTime(System.nanoTime());
            stCalculator.recordServiceTime(request);
            throughputDetector.markCompleted();
            counter.incrementCompleted();
            responseSender.send(new Response(request.getId(), RequestStatus.COMPLETED, "OK", request.measuredServiceTimeMs()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            request.setStatus(RequestStatus.FAILED);
            request.setExecutionEndNanoTime(System.nanoTime());
            responseSender.send(new Response(request.getId(), RequestStatus.FAILED, "Interrupted", request.measuredServiceTimeMs()));
        }
    }

    public synchronized void resize(int newCoreSize, int newMaximumSize) {
        int core = Math.max(1, newCoreSize);
        int max = Math.max(core, newMaximumSize);
        if (max < executor.getCorePoolSize()) {
            executor.setCorePoolSize(core);
            executor.setMaximumPoolSize(max);
        } else {
            executor.setMaximumPoolSize(max);
            executor.setCorePoolSize(core);
        }
    }

    public int getPoolSize() { return executor.getPoolSize(); }
    public int getCorePoolSize() { return executor.getCorePoolSize(); }
    public int getMaximumPoolSize() { return executor.getMaximumPoolSize(); }
    public int getActiveCount() { return executor.getActiveCount(); }
    public int getQueueLength() { return executor.getQueue().size(); }
    public long getCompletedTaskCount() { return executor.getCompletedTaskCount(); }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
    }

    private static class NamedThreadFactory implements ThreadFactory {
        private final String prefix;
        private final AtomicInteger sequence = new AtomicInteger(0);

        NamedThreadFactory(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, prefix + "-" + sequence.incrementAndGet());
            thread.setDaemon(false);
            return thread;
        }
    }
}
