package edu.aust.rbfotp.predictor;

/**
 * Runtime feature vector consumed by the Random-Forest overload predictor.
 */
public record RuntimeFeatures(
        double lambda,
        double avgServiceTimeMs,
        int poolSize,
        double throughput,
        int queueLength,
        double cpuLoad,
        double memoryUsageRatio
) {
    public double get(String featureName) {
        return switch (featureName) {
            case "lambda" -> lambda;
            case "avgServiceTimeMs" -> avgServiceTimeMs;
            case "poolSize" -> poolSize;
            case "throughput" -> throughput;
            case "queueLength" -> queueLength;
            case "cpuLoad" -> cpuLoad;
            case "memoryUsageRatio" -> memoryUsageRatio;
            default -> throw new IllegalArgumentException("Unknown feature: " + featureName);
        };
    }

    public String toCsv() {
        return String.format("%.4f,%.4f,%d,%.4f,%d,%.4f,%.4f",
                lambda, avgServiceTimeMs, poolSize, throughput, queueLength, cpuLoad, memoryUsageRatio);
    }

    public static String csvHeader() {
        return "lambda,avg_ST,pool_size,throughput,queue_len,cpu_load,memory_usage";
    }
}
