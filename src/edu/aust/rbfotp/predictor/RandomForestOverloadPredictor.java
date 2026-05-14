package edu.aust.rbfotp.predictor;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java inference-only Random Forest overload predictor.
 * Replace the default tree thresholds with your trained RF model export.
 */
public class RandomForestOverloadPredictor {
    private final List<DecisionTree> trees;
    private final double probabilityThreshold;

    public RandomForestOverloadPredictor(List<DecisionTree> trees, double probabilityThreshold) {
        if (trees == null || trees.isEmpty()) {
            throw new IllegalArgumentException("Random forest must contain at least one tree.");
        }
        this.trees = List.copyOf(trees);
        this.probabilityThreshold = probabilityThreshold;
    }

    public PredictionResult predict(RuntimeFeatures features) {
        double sum = 0.0;
        for (DecisionTree tree : trees) {
            sum += tree.predictProbability(features);
        }
        double probability = sum / trees.size();
        return new PredictionResult(probability, probability >= probabilityThreshold);
    }

    public static RandomForestOverloadPredictor defaultModel(double probabilityThreshold) {
        List<DecisionTree> trees = new ArrayList<>();

        trees.add(new DecisionTree(
                new SplitNode("queueLength", 80,
                        new SplitNode("avgServiceTimeMs", 22, new LeafNode(0.12), new LeafNode(0.45)),
                        new SplitNode("lambda", 24, new LeafNode(0.55), new LeafNode(0.91))
                )));

        trees.add(new DecisionTree(
                new SplitNode("lambda", 28,
                        new SplitNode("throughput", 12, new LeafNode(0.48), new LeafNode(0.18)),
                        new SplitNode("queueLength", 40, new LeafNode(0.56), new LeafNode(0.88))
                )));

        trees.add(new DecisionTree(
                new SplitNode("cpuLoad", 0.82,
                        new SplitNode("avgServiceTimeMs", 30, new LeafNode(0.24), new LeafNode(0.62)),
                        new LeafNode(0.94)
                )));

        trees.add(new DecisionTree(
                new SplitNode("memoryUsageRatio", 0.80,
                        new SplitNode("queueLength", 120, new LeafNode(0.21), new LeafNode(0.76)),
                        new SplitNode("lambda", 18, new LeafNode(0.52), new LeafNode(0.86))
                )));

        trees.add(new DecisionTree(
                new SplitNode("poolSize", 12,
                        new SplitNode("lambda", 18, new LeafNode(0.25), new LeafNode(0.71)),
                        new SplitNode("queueLength", 90, new LeafNode(0.34), new LeafNode(0.80))
                )));

        trees.add(new DecisionTree(
                new SplitNode("throughput", 15,
                        new SplitNode("queueLength", 60, new LeafNode(0.42), new LeafNode(0.82)),
                        new SplitNode("avgServiceTimeMs", 38, new LeafNode(0.20), new LeafNode(0.69))
                )));

        trees.add(new DecisionTree(
                new SplitNode("avgServiceTimeMs", 35,
                        new SplitNode("lambda", 30, new LeafNode(0.16), new LeafNode(0.55)),
                        new SplitNode("queueLength", 30, new LeafNode(0.63), new LeafNode(0.92))
                )));

        return new RandomForestOverloadPredictor(trees, probabilityThreshold);
    }
}
