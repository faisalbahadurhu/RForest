package edu.aust.rbfotp.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hash table for operation/tag-level service-time statistics.
 */
public class ServiceTimeTable {
    private final Map<String, ServiceTimeStats> table = new ConcurrentHashMap<>();

    public ServiceTimeStats getOrCreate(String tag) {
        return table.computeIfAbsent(tag, ignored -> new ServiceTimeStats());
    }

    public void record(String tag, long serviceTimeMs) {
        getOrCreate(tag).record(serviceTimeMs);
    }

    public double averageFor(String tag) {
        return getOrCreate(tag).averageMs();
    }

    public double globalAverageMs() {
        long count = 0;
        long total = 0;
        for (ServiceTimeStats stats : table.values()) {
            count += stats.count();
            total += stats.totalMs();
        }
        return count == 0 ? 0.0 : total / (double) count;
    }

    public static class ServiceTimeStats {
        private long count;
        private long totalMs;

        public synchronized void record(long serviceTimeMs) {
            count++;
            totalMs += Math.max(0, serviceTimeMs);
        }

        public synchronized long count() { return count; }
        public synchronized long totalMs() { return totalMs; }
        public synchronized double averageMs() {
            return count == 0 ? 0.0 : totalMs / (double) count;
        }
    }
}
