package edu.aust.rbfotp.core;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Detects completed-request throughput over a sliding time window.
 * Required component in the Random-Forest-based FOTP scheme.
 */
public class ThroughputDetector {
    private final int windowSeconds;
    private final Deque<Integer> recentCompletions;
    private int currentSecondCompletions;

    public ThroughputDetector(int windowSeconds) {
        this.windowSeconds = Math.max(1, windowSeconds);
        this.recentCompletions = new ArrayDeque<>();
    }

    public synchronized void markCompleted() {
        currentSecondCompletions++;
    }

    public synchronized void endSecond() {
        recentCompletions.addLast(currentSecondCompletions);
        currentSecondCompletions = 0;
        while (recentCompletions.size() > windowSeconds) {
            recentCompletions.removeFirst();
        }
    }

    public synchronized double getCurrentThroughput() {
        return currentSecondCompletions;
    }

    public synchronized double getAverageThroughput() {
        if (recentCompletions.isEmpty()) {
            return currentSecondCompletions;
        }
        int sum = 0;
        for (int value : recentCompletions) {
            sum += value;
        }
        return sum / (double) recentCompletions.size();
    }
}
