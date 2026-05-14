package edu.aust.rbfotp.core;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Sliding-window request frequency detector.
 */
public class FrequencyDetector {
    private final int windowSeconds;
    private final Deque<Integer> recentCounts;
    private int currentSecondCount;

    public FrequencyDetector(int windowSeconds) {
        this.windowSeconds = Math.max(1, windowSeconds);
        this.recentCounts = new ArrayDeque<>();
    }

    public synchronized void markRequest() {
        currentSecondCount++;
    }

    public synchronized void endSecond() {
        recentCounts.addLast(currentSecondCount);
        currentSecondCount = 0;
        while (recentCounts.size() > windowSeconds) {
            recentCounts.removeFirst();
        }
    }

    public synchronized double getCurrentFrequency() {
        return currentSecondCount;
    }

    public synchronized double getAverageFrequency() {
        if (recentCounts.isEmpty()) {
            return currentSecondCount;
        }
        int sum = 0;
        for (int value : recentCounts) {
            sum += value;
        }
        return sum / (double) recentCounts.size();
    }
}
