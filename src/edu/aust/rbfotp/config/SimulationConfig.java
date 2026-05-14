package edu.aust.rbfotp.config;

import java.nio.file.Path;

/**
 * Central configuration for the RBFOTP prototype.
 * Tune these values for your real PoolRunner/FOTP workload.
 */
public class SimulationConfig {
    private final int initialPoolSize;
    private final int minimumPoolSize;
    private final int maximumPoolSize;
    private final int queueCapacity;
    private final int simulationSeconds;
    private final int baseRequestsPerSecond;
    private final int burstRequestsPerSecond;
    private final int burstEverySeconds;
    private final int maxServiceTimeMs;
    private final double overloadProbabilityThreshold;
    private final double throttleProbabilityThreshold;
    private final double rejectProbabilityThreshold;
    private final int overloadQueueThreshold;
    private final double overloadAvgServiceTimeThresholdMs;
    private final double overloadCpuThreshold;
    private final Path predictorLogPath;

    private SimulationConfig(Builder builder) {
        this.initialPoolSize = builder.initialPoolSize;
        this.minimumPoolSize = builder.minimumPoolSize;
        this.maximumPoolSize = builder.maximumPoolSize;
        this.queueCapacity = builder.queueCapacity;
        this.simulationSeconds = builder.simulationSeconds;
        this.baseRequestsPerSecond = builder.baseRequestsPerSecond;
        this.burstRequestsPerSecond = builder.burstRequestsPerSecond;
        this.burstEverySeconds = builder.burstEverySeconds;
        this.maxServiceTimeMs = builder.maxServiceTimeMs;
        this.overloadProbabilityThreshold = builder.overloadProbabilityThreshold;
        this.throttleProbabilityThreshold = builder.throttleProbabilityThreshold;
        this.rejectProbabilityThreshold = builder.rejectProbabilityThreshold;
        this.overloadQueueThreshold = builder.overloadQueueThreshold;
        this.overloadAvgServiceTimeThresholdMs = builder.overloadAvgServiceTimeThresholdMs;
        this.overloadCpuThreshold = builder.overloadCpuThreshold;
        this.predictorLogPath = builder.predictorLogPath;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static SimulationConfig defaultConfig() {
        return builder().build();
    }

    public int getInitialPoolSize() { return initialPoolSize; }
    public int getMinimumPoolSize() { return minimumPoolSize; }
    public int getMaximumPoolSize() { return maximumPoolSize; }
    public int getQueueCapacity() { return queueCapacity; }
    public int getSimulationSeconds() { return simulationSeconds; }
    public int getBaseRequestsPerSecond() { return baseRequestsPerSecond; }
    public int getBurstRequestsPerSecond() { return burstRequestsPerSecond; }
    public int getBurstEverySeconds() { return burstEverySeconds; }
    public int getMaxServiceTimeMs() { return maxServiceTimeMs; }
    public double getOverloadProbabilityThreshold() { return overloadProbabilityThreshold; }
    public double getThrottleProbabilityThreshold() { return throttleProbabilityThreshold; }
    public double getRejectProbabilityThreshold() { return rejectProbabilityThreshold; }
    public int getOverloadQueueThreshold() { return overloadQueueThreshold; }
    public double getOverloadAvgServiceTimeThresholdMs() { return overloadAvgServiceTimeThresholdMs; }
    public double getOverloadCpuThreshold() { return overloadCpuThreshold; }
    public Path getPredictorLogPath() { return predictorLogPath; }

    public static class Builder {
        private int initialPoolSize = 6;
        private int minimumPoolSize = 2;
        private int maximumPoolSize = 24;
        private int queueCapacity = 500;
        private int simulationSeconds = 60;
        private int baseRequestsPerSecond = 12;
        private int burstRequestsPerSecond = 38;
        private int burstEverySeconds = 10;
        private int maxServiceTimeMs = 45;
        private double overloadProbabilityThreshold = 0.50;
        private double throttleProbabilityThreshold = 0.60;
        private double rejectProbabilityThreshold = 0.82;
        private int overloadQueueThreshold = 120;
        private double overloadAvgServiceTimeThresholdMs = 30.0;
        private double overloadCpuThreshold = 0.85;
        private Path predictorLogPath = Path.of("logs", "rf_predictor_log.csv");

        public Builder initialPoolSize(int value) { this.initialPoolSize = value; return this; }
        public Builder minimumPoolSize(int value) { this.minimumPoolSize = value; return this; }
        public Builder maximumPoolSize(int value) { this.maximumPoolSize = value; return this; }
        public Builder queueCapacity(int value) { this.queueCapacity = value; return this; }
        public Builder simulationSeconds(int value) { this.simulationSeconds = value; return this; }
        public Builder baseRequestsPerSecond(int value) { this.baseRequestsPerSecond = value; return this; }
        public Builder burstRequestsPerSecond(int value) { this.burstRequestsPerSecond = value; return this; }
        public Builder burstEverySeconds(int value) { this.burstEverySeconds = value; return this; }
        public Builder maxServiceTimeMs(int value) { this.maxServiceTimeMs = value; return this; }
        public Builder overloadProbabilityThreshold(double value) { this.overloadProbabilityThreshold = value; return this; }
        public Builder throttleProbabilityThreshold(double value) { this.throttleProbabilityThreshold = value; return this; }
        public Builder rejectProbabilityThreshold(double value) { this.rejectProbabilityThreshold = value; return this; }
        public Builder overloadQueueThreshold(int value) { this.overloadQueueThreshold = value; return this; }
        public Builder overloadAvgServiceTimeThresholdMs(double value) { this.overloadAvgServiceTimeThresholdMs = value; return this; }
        public Builder overloadCpuThreshold(double value) { this.overloadCpuThreshold = value; return this; }
        public Builder predictorLogPath(Path value) { this.predictorLogPath = value; return this; }

        public SimulationConfig build() {
            return new SimulationConfig(this);
        }
    }
}
