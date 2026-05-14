package edu.aust.rbfotp.core;

/**
 * Dynamic Thread Scheduler (DTS). It estimates a target pool size from
 * request frequency and average service time.
 */
public class DTSController {
    private final int minimumPoolSize;
    private final int maximumPoolSize;
    private final double targetUtilization;

    public DTSController(int minimumPoolSize, int maximumPoolSize, double targetUtilization) {
        this.minimumPoolSize = minimumPoolSize;
        this.maximumPoolSize = maximumPoolSize;
        this.targetUtilization = Math.max(0.1, Math.min(targetUtilization, 1.0));
    }

    public int recommendPoolSize(double lambdaPerSecond, double avgServiceTimeMs) {
        double serviceTimeSeconds = Math.max(1.0, avgServiceTimeMs) / 1000.0;
        int estimate = (int) Math.ceil((lambdaPerSecond * serviceTimeSeconds) / targetUtilization);
        return Math.max(minimumPoolSize, Math.min(maximumPoolSize, estimate));
    }
}
