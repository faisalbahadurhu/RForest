package edu.aust.rbfotp.predictor;

import edu.aust.rbfotp.core.FrequencyDetector;
import edu.aust.rbfotp.core.STCalculator;
import edu.aust.rbfotp.core.ThreadPoolManager;
import edu.aust.rbfotp.core.ThroughputDetector;
import edu.aust.rbfotp.util.SystemMetrics;

/**
 * Collects runtime features required by the RF overload predictor.
 */
public class RuntimeFeatureCollector {
    private final FrequencyDetector frequencyDetector;
    private final STCalculator stCalculator;
    private final ThroughputDetector throughputDetector;
    private final ThreadPoolManager threadPoolManager;
    private final SystemMetrics systemMetrics;

    public RuntimeFeatureCollector(FrequencyDetector frequencyDetector,
                                   STCalculator stCalculator,
                                   ThroughputDetector throughputDetector,
                                   ThreadPoolManager threadPoolManager,
                                   SystemMetrics systemMetrics) {
        this.frequencyDetector = frequencyDetector;
        this.stCalculator = stCalculator;
        this.throughputDetector = throughputDetector;
        this.threadPoolManager = threadPoolManager;
        this.systemMetrics = systemMetrics;
    }

    public RuntimeFeatures collect() {
        return new RuntimeFeatures(
                frequencyDetector.getAverageFrequency(),
                stCalculator.globalAverageServiceTimeMs(),
                Math.max(1, threadPoolManager.getPoolSize()),
                throughputDetector.getAverageThroughput(),
                threadPoolManager.getQueueLength(),
                systemMetrics.cpuLoad(),
                systemMetrics.memoryUsageRatio()
        );
    }
}
