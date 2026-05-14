package edu.aust.rbfotp.util;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * JVM/system metric utility. Uses standard Java where possible and falls back
 * safely when platform-specific values are unavailable.
 */
public class SystemMetrics {
    private final OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

    public double cpuLoad() {
        if (osBean instanceof com.sun.management.OperatingSystemMXBean extended) {
            double load = extended.getCpuLoad();
            if (!Double.isNaN(load) && load >= 0.0) {
                return load;
            }
        }
        double systemLoadAverage = osBean.getSystemLoadAverage();
        int processors = Math.max(1, osBean.getAvailableProcessors());
        if (systemLoadAverage < 0) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, systemLoadAverage / processors));
    }

    public double memoryUsageRatio() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        if (max <= 0) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, used / (double) max));
    }
}
