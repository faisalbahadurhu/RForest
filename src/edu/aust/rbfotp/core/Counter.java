package edu.aust.rbfotp.core;

import java.util.concurrent.atomic.LongAdder;

/**
 * Counts incoming, accepted, rejected, throttled, and completed requests.
 */
public class Counter {
    private final LongAdder received = new LongAdder();
    private final LongAdder accepted = new LongAdder();
    private final LongAdder rejected = new LongAdder();
    private final LongAdder throttled = new LongAdder();
    private final LongAdder completed = new LongAdder();

    public void incrementReceived() { received.increment(); }
    public void incrementAccepted() { accepted.increment(); }
    public void incrementRejected() { rejected.increment(); }
    public void incrementThrottled() { throttled.increment(); }
    public void incrementCompleted() { completed.increment(); }

    public long received() { return received.sum(); }
    public long accepted() { return accepted.sum(); }
    public long rejected() { return rejected.sum(); }
    public long throttled() { return throttled.sum(); }
    public long completed() { return completed.sum(); }
}
