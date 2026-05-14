package edu.aust.rbfotp.core;

import edu.aust.rbfotp.config.SimulationConfig;
import edu.aust.rbfotp.predictor.RuntimeFeatures;

/**
 * Generates the runtime overload state from a deterministic labeling rule.
 * Required component in the Random-Forest-based FOTP scheme.
 */
public class OverloadMonitor {
    private final SimulationConfig config;
    private volatile boolean overloaded;

    public OverloadMonitor(SimulationConfig config) {
        this.config = config;
    }

    public boolean computeActualOverloadLabel(RuntimeFeatures features) {
        boolean label = features.queueLength() >= config.getOverloadQueueThreshold()
                || features.avgServiceTimeMs() >= config.getOverloadAvgServiceTimeThresholdMs()
                || features.cpuLoad() >= config.getOverloadCpuThreshold()
                || features.lambda() > Math.max(1.0, features.throughput() * 1.75);
        overloaded = label;
        return label;
    }

    public boolean isOverloaded() {
        return overloaded;
    }
}
