package edu.aust.rbfotp.control;

import edu.aust.rbfotp.config.SimulationConfig;

/**
 * Controls the dynamic upper bound for pool expansion.
 */
public class DynamicUpperBoundController {
    private final int minimumPoolSize;
    private final int hardMaximumPoolSize;

    public DynamicUpperBoundController(SimulationConfig config) {
        this.minimumPoolSize = config.getMinimumPoolSize();
        this.hardMaximumPoolSize = config.getMaximumPoolSize();
    }

    public int computeDynamicUpperBound(double overloadProbability, int recommendedPoolSize) {
        int cap;
        if (overloadProbability >= 0.82) {
            cap = Math.max(minimumPoolSize, recommendedPoolSize);
        } else if (overloadProbability >= 0.60) {
            cap = Math.min(hardMaximumPoolSize, recommendedPoolSize + 2);
        } else {
            cap = hardMaximumPoolSize;
        }
        return Math.max(minimumPoolSize, Math.min(hardMaximumPoolSize, cap));
    }
}
